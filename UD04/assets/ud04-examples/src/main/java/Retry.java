import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Set;

public class Retry {

    private static final Set<Integer> TEMPORARY = Set.of(429, 502, 503, 504);

    /** Sends an idempotent request up to maxAttempts times, waiting more after each failure. */
    static HttpResponse<String> sendWithRetry(HttpClient client, HttpRequest request, int maxAttempts)
            throws IOException, InterruptedException {
        long waitMillis = 500;
        for (int attempt = 1; ; attempt++) {
            try {
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                if (!TEMPORARY.contains(response.statusCode()) || attempt == maxAttempts) {
                    return response;                                  // success, a final error, or no more attempts
                }
                System.out.println("Attempt " + attempt + ": " + response.statusCode());
            } catch (IOException e) {                                 // network error or timeout
                if (attempt == maxAttempts) {
                    throw e;
                }
                System.out.println("Attempt " + attempt + ": " + e.getClass().getSimpleName());
            }
            Thread.sleep(waitMillis);
            waitMillis *= 2;                                          // 0.5 s, 1 s, 2 s, 4 s...
        }
    }
}
