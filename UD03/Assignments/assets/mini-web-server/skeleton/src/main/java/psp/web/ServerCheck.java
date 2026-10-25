package psp.web;

import java.io.IOException;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Checks a running server and prints PASS or FAIL for each check, grouped by level.
 * Start the server first, and then run this class from the project folder.
 * <p>
 * Arguments: the port (8080) and the folder of the server (www).
 * <pre>mvn -q compile exec:java -Dexec.mainClass=psp.web.ServerCheck</pre>
 */
public class ServerCheck {

    private final int port;
    private final Path root;
    private int passed;
    private int failed;

    public ServerCheck(int port, Path root) {
        this.port = port;
        this.root = root;
    }

    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        Path root = Path.of(args.length > 1 ? args[1] : "www");
        ServerCheck check = new ServerCheck(port, root);
        check.run();
        System.exit(check.failed == 0 ? 0 : 1);
    }

    private void run() throws Exception {
        System.out.println("== Level 1: static files");
        checkFile("GET / is index.html", "/", "index.html", "text/html; charset=utf-8");
        checkFile("text with accents (Content-Length in bytes)", "/about.html", "about.html", "text/html; charset=utf-8");
        checkFile("CSS file", "/style.css", "style.css", "text/css; charset=utf-8");
        checkFile("binary file (PNG)", "/img/photo-01.png", "img/photo-01.png", "image/png");
        checkFile("folder -> its index.html", "/blog/", "blog/index.html", "text/html; charset=utf-8");
        checkFile("query is ignored", "/style.css?v=2", "style.css", "text/css; charset=utf-8");
        checkStatus("missing file", "GET /no-such-file.html HTTP/1.1\r\nHost: localhost\r\n\r\n", 404);
        Response post = send("POST / HTTP/1.1\r\nHost: localhost\r\nContent-Length: 0\r\n\r\n");
        check("POST -> 405 with Allow: GET", post.status == 405 && "GET".equals(post.header("Allow")),
                post.summary());
        checkStatus("malformed request line", "HELLO\r\n\r\n", 400);
        Response head = send(get("/"));
        check("Connection: close", "close".equalsIgnoreCase(head.header("Connection")), head.summary());

        System.out.println("== Level 3: many clients");
        check("20 requests at the same time", concurrent(20), "some requests failed");
        check("a silent client does not block the others", silentClientDoesNotBlock(),
                "the server waited for the silent client");

        System.out.println("== Level 4: status page and security");
        Response status = send(get("/status"));
        check("/status shows the requests", status.status == 200 && status.text().contains("Requests"),
                status.summary());
        checkNot200("path traversal with ..", "/../pom.xml");
        checkNot200("path traversal with %2e%2e", "/%2e%2e/pom.xml");
        checkNot200("path traversal with %2f", "/..%2fpom.xml");
        checkNot200("absolute path", "//etc/passwd");
        checkStatus("character \\0 in the path", get("/index.html%00.png"), 400);

        System.out.printf(Locale.ROOT, "%n%d passed, %d failed%n", passed, failed);
    }

    private void checkFile(String name, String target, String file, String type) throws IOException {
        byte[] expected = Files.readAllBytes(root.resolve(file));
        Response r = send(get(target));
        boolean ok = r.status == 200
                && type.equalsIgnoreCase(r.header("Content-Type"))
                && String.valueOf(expected.length).equals(r.header("Content-Length"))
                && Arrays.equals(expected, r.body);
        check(name, ok, r.summary() + ", expected " + expected.length + " bytes of type " + type);
    }

    private void checkStatus(String name, String request, int expected) throws IOException {
        Response r = send(request);
        check(name + " -> " + expected, r.status == expected, r.summary());
    }

    private void checkNot200(String name, String target) throws IOException {
        Response r = send(get(target));
        check(name + " -> 400, 403 or 404", r.status == 400 || r.status == 403 || r.status == 404, r.summary());
    }

    private boolean concurrent(int clients) throws Exception {
        try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<Response>> results = new ArrayList<>();
            for (int i = 0; i < clients; i++) {
                results.add(pool.submit(() -> send(get("/img/photo-02.png"))));
            }
            for (Future<Response> f : results) {
                if (f.get().status != 200) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean silentClientDoesNotBlock() throws IOException {
        try (Socket silent = new Socket("localhost", port)) {   // connects and sends nothing
            long start = System.nanoTime();
            Response r = send(get("/"));
            long millis = (System.nanoTime() - start) / 1_000_000;
            return silent.isConnected() && r.status == 200 && millis < 2000;
        }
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

    private static String get(String target) {
        return "GET " + target + " HTTP/1.1\r\nHost: localhost\r\n\r\n";
    }

    /** Sends a raw request and reads the whole response until the server closes the connection. */
    private Response send(String request) throws IOException {
        try (Socket socket = new Socket("localhost", port)) {
            socket.setSoTimeout(10_000);
            socket.getOutputStream().write(request.getBytes(StandardCharsets.ISO_8859_1));
            socket.getOutputStream().flush();
            return Response.parse(socket.getInputStream().readAllBytes());
        } catch (IOException e) {
            return new Response(-1, List.of(), new byte[0], e.toString());
        }
    }

    private record Response(int status, List<String> headers, byte[] body, String error) {

        static Response parse(byte[] raw) {
            int end = indexOf(raw, "\r\n\r\n".getBytes(StandardCharsets.ISO_8859_1));
            if (end < 0) {
                return new Response(-1, List.of(), new byte[0], "no empty line after the headers");
            }
            String[] lines = new String(raw, 0, end, StandardCharsets.ISO_8859_1).split("\r\n");
            String[] statusLine = lines[0].split(" ");
            int status;
            try {
                status = Integer.parseInt(statusLine[1]);
            } catch (RuntimeException e) {
                return new Response(-1, List.of(), new byte[0], "bad status line: " + lines[0]);
            }
            return new Response(status, List.of(lines).subList(1, lines.length),
                    Arrays.copyOfRange(raw, end + 4, raw.length), null);
        }

        String header(String name) {
            for (String h : headers) {
                int colon = h.indexOf(':');
                if (colon > 0 && h.substring(0, colon).strip().equalsIgnoreCase(name)) {
                    return h.substring(colon + 1).strip();
                }
            }
            return null;
        }

        String text() {
            return new String(body, StandardCharsets.UTF_8);
        }

        String summary() {
            if (error != null) {
                return error;
            }
            return "got " + status + ", Content-Type " + header("Content-Type")
                    + ", Content-Length " + header("Content-Length") + ", body " + body.length + " bytes";
        }

        private static int indexOf(byte[] data, byte[] pattern) {
            outer:
            for (int i = 0; i <= data.length - pattern.length; i++) {
                for (int j = 0; j < pattern.length; j++) {
                    if (data[i + j] != pattern[j]) {
                        continue outer;
                    }
                }
                return i;
            }
            return -1;
        }
    }
}
