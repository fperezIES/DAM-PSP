package psp.booking;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Checks the security of a running booking service (assignment 4.T2) and prints PASS or FAIL
 * for each check, grouped by level. It also reads the database file, as an attacker who has
 * stolen it would do.
 * <p>
 * Arguments: the base URL (http://localhost:8080) and the database file (bookings.db).
 * It needs the password of the administrator in the secret ADMIN_PASSWORD, like the service.
 * <pre>mvn -q compile exec:java -Dexec.mainClass=psp.booking.SecurityCheck</pre>
 * It creates two users with random names and some bookings, and deletes the bookings at the end.
 */
public class SecurityCheck {

    private record Response(int status, String body, String authenticate) {
        String summary() {
            String text = body.length() > 150 ? body.substring(0, 150) + "..." : body;
            return "got " + status + " " + text;
        }
    }

    private final ObjectMapper json = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private final String base;
    private final Path dbFile;
    private final List<Long> created = new ArrayList<>();
    private String adminToken;
    private int passed;
    private int failed;

    public SecurityCheck(String base, Path dbFile) {
        this.base = base.endsWith("/") ? base.substring(0, base.length() - 1) : base;
        this.dbFile = dbFile;
    }

    public static void main(String[] args) throws Exception {
        SecurityCheck check = new SecurityCheck(args.length > 0 ? args[0] : "http://localhost:8080",
                Path.of(args.length > 1 ? args[1] : "bookings.db"));
        try {
            check.run();
        } catch (IOException e) {
            System.out.println("\nCannot connect to the service: " + e);
            System.out.println("Is it running? Start it first.");
            System.exit(2);
        }
        System.exit(check.failed == 0 ? 0 : 1);
    }

    private void run() throws Exception {
        String adminPassword = Secrets.require("ADMIN_PASSWORD");
        String suffix = Integer.toString(ThreadLocalRandom.current().nextInt(1_000_000), 36);
        String ana = "ana_" + suffix;
        String ben = "ben_" + suffix;
        String password = "Pass-" + suffix + "-long-enough";          // the same for both, on purpose

        System.out.println("== Level 1: users and passwords");
        check("POST /users without token -> 401", send("POST", "/users", newUser(ana, password, "USER"), null).status == 401, "");
        Response admin = send("POST", "/login", login("admin", adminPassword), null);
        adminToken = parse(admin).path("token").asText(null);
        check("POST /login of admin -> 200 with a token", admin.status == 200 && adminToken != null, admin.summary());
        if (adminToken == null) {
            System.out.println("\nCannot continue without the token of admin. Is ADMIN_PASSWORD the same as in the service?");
            failed++;
            return;
        }
        Response createAna = send("POST", "/users", newUser(ana, password, "USER"), adminToken);
        check("admin creates a USER -> 201", createAna.status == 201, createAna.summary());
        Response createBen = send("POST", "/users", newUser(ben, password, "USER"), adminToken);
        check("admin creates another USER -> 201", createBen.status == 201, createBen.summary());
        check("the response has no password or hash", !hasSecret(createAna.body), createAna.summary());
        check("the same username again -> 409", send("POST", "/users", newUser(ana, password, "USER"), adminToken).status == 409, "");
        check("a password of 14 characters -> 400",
                send("POST", "/users", newUser("carla_" + suffix, "short-pass-123", "USER"), adminToken).status == 400, "");
        Response list = send("GET", "/users", null, adminToken);
        check("GET /users (admin) -> 200 without passwords or hashes", list.status == 200 && !hasSecret(list.body), list.summary());
        checkStoredPasswords(ana, ben, password);

        System.out.println("== Level 2: login and tokens");
        Response wrong = send("POST", "/login", login(ana, password + "x"), null);
        Response unknown = send("POST", "/login", login("nobody_" + suffix, password), null);
        check("wrong password -> 401", wrong.status == 401, wrong.summary());
        check("unknown user -> 401 with the same message", unknown.status == 401
                && parse(unknown).path("message").asText().equals(parse(wrong).path("message").asText()), unknown.summary());
        check("SQL injection in the username -> 401", send("POST", "/login", login("admin' --", "x"), null).status == 401, "");
        Response anaLogin = send("POST", "/login", login(ana, password), null);
        String anaToken = parse(anaLogin).path("token").asText(null);
        check("POST /login of a user -> 200 with a token", anaLogin.status == 200 && anaToken != null, anaLogin.summary());
        check("the token is long and random (32+ characters)", anaToken != null && anaToken.length() >= 32
                && !anaToken.contains(ana), "token: " + anaToken);
        String benToken = parse(send("POST", "/login", login(ben, password), null)).path("token").asText(null);
        Response me = send("GET", "/me", null, anaToken);
        check("GET /me with the token -> the user", me.status == 200 && ana.equals(parse(me).path("username").asText()), me.summary());
        Response noToken = send("GET", "/me", null, null);
        check("GET /me without token -> 401 with WWW-Authenticate", noToken.status == 401
                && noToken.authenticate != null, noToken.summary());
        check("GET /me with an invented token -> 401", send("GET", "/me", null, "invented-token-1234567890abcdefghijk").status == 401, "");
        String shortToken = parse(send("POST", "/login", login(ana, password), null)).path("token").asText(null);
        check("POST /logout -> 204", send("POST", "/logout", null, shortToken).status == 204, "");
        check("the token does not work after the logout -> 401", send("GET", "/me", null, shortToken).status == 401, "");

        System.out.println("== Level 3: roles and access policies");
        check("GET /health without token -> 200", send("GET", "/health", null, null).status == 200, "");
        check("GET /rooms without token -> 200", send("GET", "/rooms", null, null).status == 200, "");
        check("GET /bookings without token -> 401", send("GET", "/bookings", null, null).status == 401, "");
        LocalDate date = LocalDate.now().plusDays(500 + ThreadLocalRandom.current().nextInt(3000));
        String secretNote = "Secret note " + suffix;
        Response booked = send("POST", "/bookings", booking(4, date, 3, "Exam", secretNote, null), anaToken);
        long id = parse(booked).path("id").asLong(-1);
        if (booked.status == 201) {
            created.add(id);
        }
        check("a USER books -> 201, bookedBy is the user of the token", booked.status == 201
                && ana.equals(parse(booked).path("bookedBy").asText()), booked.summary());
        Response spoof = send("POST", "/bookings", booking(4, date, 4, "Exam", null, ben), anaToken);
        boolean spoofed = spoof.status == 201 && ben.equals(parse(spoof).path("bookedBy").asText());
        if (spoof.status == 201) {
            created.add(parse(spoof).path("id").asLong());
        }
        check("bookedBy in the body cannot choose the owner", !spoofed, spoof.summary());
        Response asOwner = send("GET", "/bookings/" + id, null, anaToken);
        check("the owner sees the notes", secretNote.equals(parse(asOwner).path("notes").asText(null)), asOwner.summary());
        Response asOther = send("GET", "/bookings/" + id, null, benToken);
        check("another USER sees the booking without the notes", asOther.status == 200
                && !asOther.body.contains(secretNote), asOther.summary());
        Response listOther = send("GET", "/bookings?date=" + date, null, benToken);
        check("... also in GET /bookings", listOther.status == 200 && !listOther.body.contains(secretNote), listOther.summary());
        check("another USER cancels it -> 403", send("DELETE", "/bookings/" + id, null, benToken).status == 403, "");
        check("a USER: GET /users -> 403", send("GET", "/users", null, benToken).status == 403, "");
        check("a USER: GET /status -> 403", send("GET", "/status", null, benToken).status == 403, "");
        check("a USER: POST /users -> 403", send("POST", "/users", newUser("eve_" + suffix, password, "ADMIN"), benToken).status == 403, "");
        Response adminSees = send("GET", "/bookings/" + id, null, adminToken);
        check("an ADMIN sees the notes", secretNote.equals(parse(adminSees).path("notes").asText(null)), adminSees.summary());
        Response second = send("POST", "/bookings", booking(4, date, 5, "Meeting", secretNote, null), anaToken);
        long id2 = parse(second).path("id").asLong(-1);
        if (second.status == 201) {
            created.add(id2);
        }
        check("the owner cancels it -> 204", send("DELETE", "/bookings/" + id2, null, anaToken).status == 204, "");

        System.out.println("== Level 4: encrypted notes (reading the database file)");
        checkStoredNotes(id, id2, secretNote);

        for (long b : created) {
            send("DELETE", "/bookings/" + b, null, adminToken);
        }
        System.out.printf(Locale.ROOT, "%n%d passed, %d failed%n", passed, failed);
    }

    /** Level 1: what an attacker with the file of the database sees in the table users. */
    private void checkStoredPasswords(String ana, String ben, String password) {
        if (!Files.exists(dbFile)) {
            check("the database file exists: " + dbFile.toAbsolutePath(), false, "run SecurityCheck from the project folder");
            return;
        }
        try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + dbFile)) {
            String hashAna = column(c, "SELECT password_hash FROM users WHERE username = ?", ana);
            String hashBen = column(c, "SELECT password_hash FROM users WHERE username = ?", ben);
            check("the database does not contain the password", hashAna != null && !hashAna.contains(password),
                    "password_hash = " + hashAna);
            check("the hash is PBKDF2, bcrypt or Argon2", hashAna != null && (hashAna.startsWith("pbkdf2")
                    || hashAna.startsWith("$2") || hashAna.startsWith("$argon2")), "password_hash = " + hashAna);
            check("the same password gives different hashes (salt)", hashAna != null && !hashAna.equals(hashBen),
                    hashAna + " / " + hashBen);
        } catch (SQLException e) {
            check("read the table users", false, e.getMessage());
        }
    }

    /** Level 4: the notes in the file must be encrypted, with a different ciphertext each time. */
    private void checkStoredNotes(long id1, long id2, String secretNote) {
        try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + dbFile)) {
            String stored1 = column(c, "SELECT notes FROM bookings WHERE id = ?", String.valueOf(id1));
            String all = column(c, "SELECT group_concat(coalesce(notes, ''), '|') FROM bookings WHERE id = ?", String.valueOf(id1));
            check("the notes are not in clear in the database", stored1 != null && !all.contains(secretNote),
                    "notes = " + stored1);
            check("the stored notes are Base64 (IV + ciphertext + tag)", stored1 != null
                    && stored1.matches("[A-Za-z0-9+/=_-]{40,}"), "notes = " + stored1);
        } catch (SQLException e) {
            check("read the table bookings", false, e.getMessage());
        }
        try {
            Response a = send("POST", "/bookings", booking(5, LocalDate.now().plusDays(4000), 1, "x", secretNote, null), adminToken);
            Response b = send("POST", "/bookings", booking(5, LocalDate.now().plusDays(4000), 2, "x", secretNote, null), adminToken);
            long ia = parse(a).path("id").asLong(-1);
            long ib = parse(b).path("id").asLong(-1);
            created.add(ia);
            created.add(ib);
            try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + dbFile)) {
                String sa = column(c, "SELECT notes FROM bookings WHERE id = ?", String.valueOf(ia));
                String sb = column(c, "SELECT notes FROM bookings WHERE id = ?", String.valueOf(ib));
                check("the same notes give different ciphertexts (random IV)", sa != null && sb != null && !sa.equals(sb),
                        sa + " / " + sb);
            }
        } catch (Exception e) {
            check("compare two ciphertexts", false, e.toString());
        }
    }

    private static String column(Connection c, String sql, String param) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    private void check(String name, boolean ok, String detail) {
        if (ok) {
            passed++;
            System.out.println("  PASS " + name);
        } else {
            failed++;
            System.out.println("  FAIL " + name + (detail.isEmpty() ? "" : "  (" + detail + ")"));
        }
    }

    private static boolean hasSecret(String body) {
        String lower = body.toLowerCase(Locale.ROOT);
        return lower.contains("password") || lower.contains("hash") || lower.contains("pbkdf2");
    }

    private String login(String username, String password) {
        return json.createObjectNode().put("username", username).put("password", password).toString();
    }

    private String newUser(String username, String password, String role) {
        return json.createObjectNode().put("username", username).put("fullName", "Test " + username)
                .put("password", password).put("role", role).toString();
    }

    private String booking(long room, LocalDate date, int slot, String purpose, String notes, String bookedBy) {
        var node = json.createObjectNode().put("roomId", room).put("date", date.toString())
                .put("slot", slot).put("purpose", purpose);
        if (notes != null) {
            node.put("notes", notes);
        }
        if (bookedBy != null) {
            node.put("bookedBy", bookedBy);
        }
        return node.toString();
    }

    private JsonNode parse(Response r) {
        try {
            return r.body.isBlank() ? json.createObjectNode() : json.readTree(r.body);
        } catch (IOException e) {
            return json.createObjectNode();
        }
    }

    private Response send(String method, String path, String body, String token) throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(base + path))
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json");
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        if (body == null) {
            builder.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            builder.header("Content-Type", "application/json").method(method, HttpRequest.BodyPublishers.ofString(body));
        }
        HttpResponse<String> r = http.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        return new Response(r.statusCode(), r.body(), r.headers().firstValue("WWW-Authenticate").orElse(null));
    }
}
