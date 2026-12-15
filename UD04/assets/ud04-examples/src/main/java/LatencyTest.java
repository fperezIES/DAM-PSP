import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** USERS simulated users send REQUESTS requests each. Prints the throughput and the latencies. */
public class LatencyTest {

    private static final int USERS = 50;
    private static final int REQUESTS = 40;

    public static void main(String[] args) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:7070/contacts")).build();
        List<Long> latencies = Collections.synchronizedList(new ArrayList<>());

        long start = System.nanoTime();
        try (ExecutorService users = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int u = 0; u < USERS; u++) {
                users.submit(() -> {
                    for (int r = 0; r < REQUESTS; r++) {
                        long t0 = System.nanoTime();
                        client.send(request, HttpResponse.BodyHandlers.discarding());
                        latencies.add(System.nanoTime() - t0);             // time of this request
                    }
                    return null;
                });
            }
        }
        double seconds = (System.nanoTime() - start) / 1e9;

        List<Long> sorted = new ArrayList<>(latencies);
        Collections.sort(sorted);
        System.out.printf(Locale.ROOT, "%d requests in %.2f s: %.0f requests/s%n",
                sorted.size(), seconds, sorted.size() / seconds);
        System.out.printf(Locale.ROOT, "average %.1f ms, p50 %.1f ms, p95 %.1f ms, p99 %.1f ms, max %.1f ms%n",
                sorted.stream().mapToLong(Long::longValue).average().orElse(0) / 1e6,
                percentile(sorted, 50) / 1e6, percentile(sorted, 95) / 1e6,
                percentile(sorted, 99) / 1e6, sorted.getLast() / 1e6);
    }

    /** The value below which p% of the values are. */
    static long percentile(List<Long> sorted, int p) {
        int index = (int) Math.ceil(p / 100.0 * sorted.size()) - 1;
        return sorted.get(Math.max(index, 0));
    }
}
