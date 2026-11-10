package psp.booking;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Checks GET /health every half second, like the monitoring services of real companies
 * (Uptime Kuma, UptimeRobot, the health checks of Docker and Kubernetes...).
 * It prints a line each time the state changes, and the availability at the end.
 * <p>
 * Arguments: the seconds to watch (60) and the base URL.
 * <pre>mvn -q compile exec:java -Dexec.mainClass=psp.booking.UptimeMonitor -Dexec.arguments=60</pre>
 */
public class UptimeMonitor {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");
    private static final long INTERVAL_MS = 500;

    public static void main(String[] args) throws InterruptedException {
        int seconds = args.length > 0 ? Integer.parseInt(args[0]) : 60;
        String base = args.length > 1 ? args[1] : "http://localhost:8080";
        HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(1)).build();
        HttpRequest request = HttpRequest.newBuilder(URI.create(base + "/health"))
                .timeout(Duration.ofSeconds(2)).build();

        System.out.printf("Watching %s/health for %d s (Ctrl+C to stop before)%n", base, seconds);
        int checks = 0;
        int up = 0;
        String last = null;
        long downSince = 0;
        long longestOutage = 0;
        long end = System.currentTimeMillis() + seconds * 1000L;
        while (System.currentTimeMillis() < end) {
            long start = System.currentTimeMillis();
            String state;
            try {
                HttpResponse<String> r = http.send(request, HttpResponse.BodyHandlers.ofString());
                state = r.statusCode() == 200 ? "UP" : "DOWN (status " + r.statusCode() + ")";
            } catch (Exception e) {
                state = "DOWN (" + e.getClass().getSimpleName() + ")";
            }
            checks++;
            boolean isUp = state.equals("UP");
            if (isUp) {
                up++;
                if (downSince > 0) {
                    longestOutage = Math.max(longestOutage, start - downSince);
                    downSince = 0;
                }
            } else if (downSince == 0) {
                downSince = start;
            }
            if (!state.equals(last)) {
                long took = System.currentTimeMillis() - start;
                System.out.printf(Locale.ROOT, "%s %s (%d ms)%n", LocalTime.now().format(TIME), state, took);
                last = state;
            }
            Thread.sleep(Math.max(0, INTERVAL_MS - (System.currentTimeMillis() - start)));
        }
        if (downSince > 0) {
            longestOutage = Math.max(longestOutage, System.currentTimeMillis() - downSince);
        }
        System.out.printf(Locale.ROOT, "%nAvailability: %.1f%% (%d of %d checks UP), longest outage: %.1f s%n",
                100.0 * up / checks, up, checks, longestOutage / 1000.0);
    }
}
