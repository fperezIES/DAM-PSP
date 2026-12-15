import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/** Checks the main operations of the contacts service. Start the service first. */
public class ContactsSmokeTest {

    private static final String BASE = "http://localhost:7070";
    private static final HttpClient client = HttpClient.newHttpClient();
    private static int failures = 0;

    public static void main(String[] args) throws Exception {
        HttpResponse<String> created = send("POST", "/contacts",
                "{\"name\": \"Test\", \"phone\": \"600000000\"}");
        check("POST -> 201", created.statusCode() == 201);
        String location = created.headers().firstValue("Location").orElse("");
        check("Location header", location.startsWith("/contacts/"));

        check("GET it -> 200", send("GET", location, null).statusCode() == 200);
        check("invalid phone -> 400", send("POST", "/contacts",
                "{\"name\": \"Test\", \"phone\": \"12\"}").statusCode() == 400);
        check("DELETE -> 204", send("DELETE", location, null).statusCode() == 204);
        check("GET it again -> 404", send("GET", location, null).statusCode() == 404);

        System.out.println(failures == 0 ? "All checks passed" : failures + " checks failed");
        System.exit(failures == 0 ? 0 : 1);
    }

    private static HttpResponse<String> send(String method, String path, String json) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(BASE + path));
        if (json == null) {
            b.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            b.header("Content-Type", "application/json").method(method, HttpRequest.BodyPublishers.ofString(json));
        }
        return client.send(b.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS " : "FAIL ") + name);
        if (!ok) {
            failures++;
        }
    }
}
