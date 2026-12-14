package psp.booking;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Checks a running service and prints PASS or FAIL for each check, grouped by level.
 * Start the service first, and then run this class.
 * <p>
 * Argument: the base URL of the service (http://localhost:8080).
 * <pre>mvn -q compile exec:java -Dexec.mainClass=psp.booking.ApiCheck</pre>
 * The checks create bookings on random dates far in the future, and delete them at the end.
 */
public class ApiCheck {

    private record Response(int status, String type, String location, String body) {
        String summary() {
            String text = body.length() > 160 ? body.substring(0, 160) + "..." : body;
            return "got " + status + " " + text;
        }
    }

    private final ObjectMapper json = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private final String base;
    private final List<Long> created = new ArrayList<>();
    private int passed;
    private int failed;

    public ApiCheck(String base) {
        this.base = base.endsWith("/") ? base.substring(0, base.length() - 1) : base;
    }

    public static void main(String[] args) throws Exception {
        ApiCheck check = new ApiCheck(args.length > 0 ? args[0] : "http://localhost:8080");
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
        System.out.println("== Level 1: rooms");
        Response rooms = get("/rooms");
        check("GET /rooms -> 200 with JSON", rooms.status == 200 && isJson(rooms), rooms.summary());
        JsonNode list = parse(rooms);
        check("GET /rooms returns the 6 rooms", list.isArray() && list.size() == 6, rooms.summary());
        check("each room has id, name, capacity and computers",
                list.isArray() && !list.isEmpty() && list.get(0).has("id") && list.get(0).has("name")
                        && list.get(0).has("capacity") && list.get(0).has("computers"), rooms.summary());
        Response pcs = get("/rooms?computers=true");
        check("?computers=true -> only the 2 labs", parse(pcs).size() == 2, pcs.summary());
        Response big = get("/rooms?minCapacity=25");
        check("?minCapacity=25 -> 3 rooms", parse(big).size() == 3, big.summary());
        Response both = get("/rooms?minCapacity=22&computers=true");
        check("?minCapacity=22&computers=true -> 1 room", parse(both).size() == 1, both.summary());
        Response room = get("/rooms/3");
        check("GET /rooms/3 -> Computer lab B201", room.status == 200
                && "Computer lab B201".equals(parse(room).path("name").asText()), room.summary());
        checkError("GET /rooms/99", get("/rooms/99"), 404);
        checkError("GET /rooms/abc", get("/rooms/abc"), 400);
        checkError("GET /rooms?minCapacity=-1", get("/rooms?minCapacity=-1"), 400);
        checkError("GET /no-such-route", get("/no-such-route"), 404);

        System.out.println("== Level 2: bookings");
        LocalDate date = LocalDate.now().plusDays(400 + ThreadLocalRandom.current().nextInt(3000));
        String booking = bookingJson(4, date, 3, "Ana García", "Exam of 2DAM");
        Response post = send("POST", "/bookings", booking);
        JsonNode b = parse(post);
        long id = b.path("id").asLong(-1);
        if (post.status == 201) {
            created.add(id);
        }
        check("POST /bookings -> 201 with the new booking", post.status == 201 && id > 0
                && b.path("roomId").asLong() == 4 && date.toString().equals(b.path("date").asText())
                && b.path("slot").asInt() == 3 && "Ana García".equals(b.path("bookedBy").asText()), post.summary());
        check("Location: /bookings/{id}", ("/bookings/" + id).equals(post.location)
                || (base + "/bookings/" + id).equals(post.location), "Location: " + post.location);
        Response one = get("/bookings/" + id);
        check("GET /bookings/{id} -> the same booking", one.status == 200 && parse(one).equals(b), one.summary());
        Response byDate = get("/bookings?date=" + date);
        check("GET /bookings?date=... -> contains it", contains(parse(byDate), id), byDate.summary());
        Response byRoom = get("/bookings?roomId=4&date=" + date);
        check("GET /bookings?roomId=4&date=... -> contains it", contains(parse(byRoom), id), byRoom.summary());
        Response other = get("/bookings?roomId=5&date=" + date);
        check("GET /bookings?roomId=5&date=... -> empty", parse(other).isArray() && parse(other).isEmpty(),
                other.summary());
        Response again = send("POST", "/bookings", bookingJson(4, date, 3, "Ben", ""));
        checkError("same room, date and slot", again, 409);

        Response empty = send("POST", "/bookings", "{}");
        checkError("POST {} (no fields)", empty, 400);
        check("400 lists every missing field (4 problems)", parse(empty).path("details").size() == 4,
                empty.summary());
        checkError("slot 7", send("POST", "/bookings", bookingJson(4, date, 7, "Ana", "")), 400);
        checkError("date 2026-13-01", send("POST", "/bookings",
                bookingJson(4, null, 2, "Ana", "").replace("null", "\"2026-13-01\"")), 400);
        checkError("date in the past", send("POST", "/bookings",
                bookingJson(4, LocalDate.now().minusDays(1), 2, "Ana", "")), 400);
        checkError("room that does not exist", send("POST", "/bookings", bookingJson(99, date, 2, "Ana", "")), 400);
        checkError("blank bookedBy", send("POST", "/bookings", bookingJson(4, date, 2, "   ", "")), 400);
        checkError("bookedBy of 61 characters", send("POST", "/bookings",
                bookingJson(4, date, 2, "x".repeat(61), "")), 400);
        checkError("body that is not JSON", send("POST", "/bookings", "{\"roomId\": 4,"), 400);

        Response delete = send("DELETE", "/bookings/" + id, null);
        check("DELETE /bookings/{id} -> 204", delete.status == 204, delete.summary());
        if (delete.status == 204) {
            created.remove(id);
        }
        checkError("GET a deleted booking", get("/bookings/" + id), 404);
        checkError("DELETE it again", send("DELETE", "/bookings/" + id, null), 404);

        System.out.println("== Level 3: many clients and availability");
        Response health = get("/health");
        check("GET /health -> 200 {\"status\":\"UP\"...}", health.status == 200
                && "UP".equals(parse(health).path("status").asText()), health.summary());
        Response status = get("/status");
        check("GET /status -> requests and statusCodes", status.status == 200
                && parse(status).path("requests").asLong() > 0 && parse(status).has("statusCodes"), status.summary());
        check("100 GET /rooms at the same time -> all 200", sameTime(100, () -> get("/rooms")) == 100,
                "some requests failed");
        checkRace(date);

        cleanUp();
        System.out.printf(Locale.ROOT, "%n%d passed, %d failed%n", passed, failed);
    }

    /** 50 clients book the same slot at the same time: exactly one must win. */
    private void checkRace(LocalDate date) throws Exception {
        String body = bookingJson(2, date, 5, "Race", "");
        List<Response> results = new ArrayList<>();
        try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<Response>> futures = new ArrayList<>();
            for (int i = 0; i < 50; i++) {
                futures.add(pool.submit(() -> send("POST", "/bookings", body)));
            }
            for (Future<Response> f : futures) {
                results.add(f.get());
            }
        }
        long ok = results.stream().filter(r -> r.status == 201).count();
        long conflicts = results.stream().filter(r -> r.status == 409).count();
        results.stream().filter(r -> r.status == 201).forEach(r -> created.add(parse(r).path("id").asLong()));
        JsonNode stored = parse(get("/bookings?roomId=2&date=" + date));
        check("50 POST of the same slot at the same time -> one 201 and 49 409",
                ok == 1 && conflicts == 49, ok + " x 201, " + conflicts + " x 409");
        int count = stored.isArray() ? stored.size() : 0;
        check("... and the slot has only one booking", count == 1, count + " bookings stored");
    }

    private void cleanUp() throws IOException, InterruptedException {
        for (long id : created) {
            send("DELETE", "/bookings/" + id, null);
        }
    }

    private interface Call {
        Response call() throws Exception;
    }

    private int sameTime(int clients, Call call) throws Exception {
        int ok = 0;
        try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<Response>> futures = new ArrayList<>();
            for (int i = 0; i < clients; i++) {
                futures.add(pool.submit(call::call));
            }
            for (Future<Response> f : futures) {
                if (f.get().status == 200) {
                    ok++;
                }
            }
        }
        return ok;
    }

    private void checkError(String name, Response r, int expected) {
        JsonNode error = parse(r);
        check(name + " -> " + expected + " with JSON error", r.status == expected && isJson(r)
                && error.path("status").asInt() == expected && error.hasNonNull("message"), r.summary());
    }

    private void check(String name, boolean ok, String detail) {
        if (ok) {
            passed++;
            System.out.println("  PASS " + name);
        } else {
            failed++;
            System.out.println("  FAIL " + name + "  (" + detail + ")");
        }
    }

    private static boolean contains(JsonNode list, long id) {
        for (JsonNode n : list) {
            if (n.path("id").asLong() == id) {
                return true;
            }
        }
        return false;
    }

    private String bookingJson(long room, LocalDate date, int slot, String name, String purpose) {
        var node = json.createObjectNode();
        node.put("roomId", room);
        node.put("date", date == null ? null : date.toString());
        node.put("slot", slot);
        node.put("bookedBy", name);
        node.put("purpose", purpose);
        return node.toString();
    }

    private static boolean isJson(Response r) {
        return r.type != null && r.type.startsWith("application/json");
    }

    private JsonNode parse(Response r) {
        try {
            return r.body.isBlank() ? json.createObjectNode() : json.readTree(r.body);
        } catch (IOException e) {
            return json.createObjectNode();
        }
    }

    private Response get(String path) throws IOException, InterruptedException {
        return send("GET", path, null);
    }

    private Response send(String method, String path, String body) throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(base + path))
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json");
        if (body == null) {
            builder.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            builder.header("Content-Type", "application/json")
                    .method(method, HttpRequest.BodyPublishers.ofString(body));
        }
        HttpResponse<String> r = http.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        return new Response(r.statusCode(), r.headers().firstValue("Content-Type").orElse(null),
                r.headers().firstValue("Location").orElse(null), r.body());
    }
}
