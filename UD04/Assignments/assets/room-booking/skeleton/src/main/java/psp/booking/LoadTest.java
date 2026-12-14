package psp.booking;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.LongAdder;

/**
 * Simulates many users of the service at the same time, and checks that no slot is booked twice.
 * <p>
 * Arguments: the number of users (50), the requests of each user (20) and the base URL.
 * <pre>mvn -q compile exec:java -Dexec.mainClass=psp.booking.LoadTest -Dexec.arguments=50,20</pre>
 * Each user repeats: list the rooms, list the bookings of a day, and try to book a random slot
 * of a small set of rooms and days, so many users try to book the same slots. Expected answers
 * are 200, 201 and 409 (slot taken). At the end, the bookings of the test are deleted.
 */
public class LoadTest {

    private static final int ROOMS = 3;
    private static final int DAYS = 2;

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private final ObjectMapper json = new ObjectMapper();
    private final String base;
    private final List<Long> latencies = Collections.synchronizedList(new ArrayList<>());
    private final Map<Integer, LongAdder> statusCodes = new ConcurrentHashMap<>();
    private final AtomicInteger networkErrors = new AtomicInteger();
    private final Set<Long> created = ConcurrentHashMap.newKeySet();
    private final List<LocalDate> days = new ArrayList<>();

    public LoadTest(String base) {
        this.base = base;
        LocalDate first = LocalDate.now().plusDays(4000 + ThreadLocalRandom.current().nextInt(3000));
        for (int d = 0; d < DAYS; d++) {
            days.add(first.plusDays(d));
        }
    }

    public static void main(String[] args) throws Exception {
        int users = args.length > 0 ? Integer.parseInt(args[0]) : 50;
        int requests = args.length > 1 ? Integer.parseInt(args[1]) : 20;
        String base = args.length > 2 ? args[2] : "http://localhost:8080";
        new LoadTest(base).run(users, requests);
    }

    private void run(int users, int requests) throws Exception {
        System.out.printf(Locale.ROOT, "%d users x %d requests against %s%n", users, requests, base);
        long start = System.nanoTime();
        try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int u = 0; u < users; u++) {
                int user = u;
                pool.submit(() -> user(user, requests));
            }
        }
        double seconds = (System.nanoTime() - start) / 1e9;

        List<Long> sorted = new ArrayList<>(latencies);
        Collections.sort(sorted);
        int total = sorted.size();
        System.out.printf(Locale.ROOT, "%n%d requests in %.2f s: %.0f requests/s%n", total, seconds, total / seconds);
        if (total > 0) {
            System.out.printf(Locale.ROOT, "Latency: p50 %.1f ms, p95 %.1f ms, p99 %.1f ms, max %.1f ms%n",
                    ms(percentile(sorted, 50)), ms(percentile(sorted, 95)), ms(percentile(sorted, 99)),
                    ms(sorted.getLast()));
        }
        Map<Integer, Long> codes = new TreeMap<>();
        statusCodes.forEach((code, n) -> codes.put(code, n.sum()));
        System.out.println("Status codes: " + codes + (networkErrors.get() > 0
                ? ", network errors: " + networkErrors.get() : ""));
        long unexpected = codes.entrySet().stream()
                .filter(e -> e.getKey() != 200 && e.getKey() != 201 && e.getKey() != 409)
                .mapToLong(Map.Entry::getValue).sum() + networkErrors.get();

        int duplicates = countDuplicates();
        System.out.println();
        System.out.println(unexpected == 0 ? "PASS no unexpected errors" : "FAIL " + unexpected + " unexpected errors");
        System.out.println(duplicates == 0 ? "PASS no slot was booked twice"
                : "FAIL " + duplicates + " slots were booked more than once");
        for (long id : created) {
            send("DELETE", "/bookings/" + id, null);
        }
    }

    private void user(int user, int requests) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int r = 0; r < requests; r++) {
            switch (r % 3) {
                case 0 -> send("GET", "/rooms", null);
                case 1 -> send("GET", "/bookings?date=" + days.get(random.nextInt(DAYS)), null);
                default -> {
                    String body = String.format(Locale.ROOT,
                            "{\"roomId\":%d,\"date\":\"%s\",\"slot\":%d,\"bookedBy\":\"Load user %d\",\"purpose\":\"Load test\"}",
                            1 + random.nextInt(ROOMS), days.get(random.nextInt(DAYS)), 1 + random.nextInt(6), user);
                    HttpResponse<String> response = send("POST", "/bookings", body);
                    if (response != null && response.statusCode() == 201) {
                        try {
                            created.add(json.readTree(response.body()).path("id").asLong());
                        } catch (Exception e) {
                            // the id is only needed to clean up
                        }
                    }
                }
            }
        }
    }

    /** Reads the bookings of the test days and counts the slots with more than one booking. */
    private int countDuplicates() throws Exception {
        int duplicates = 0;
        for (LocalDate day : days) {
            HttpResponse<String> r = send("GET", "/bookings?date=" + day, null);
            if (r == null || r.statusCode() != 200) {
                continue;
            }
            Set<String> seen = new HashSet<>();
            for (JsonNode b : json.readTree(r.body())) {
                created.add(b.path("id").asLong());
                if (!seen.add(b.path("roomId").asLong() + "/" + b.path("slot").asInt())) {
                    duplicates++;
                }
            }
        }
        return duplicates;
    }

    private HttpResponse<String> send(String method, String path, String body) {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(base + path))
                .timeout(Duration.ofSeconds(30));
        if (body == null) {
            builder.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            builder.header("Content-Type", "application/json")
                    .method(method, HttpRequest.BodyPublishers.ofString(body));
        }
        long start = System.nanoTime();
        try {
            HttpResponse<String> r = http.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            latencies.add(System.nanoTime() - start);
            statusCodes.computeIfAbsent(r.statusCode(), c -> new LongAdder()).increment();
            return r;
        } catch (Exception e) {
            if (networkErrors.getAndIncrement() == 0) {
                System.out.println("Network error: " + e);
            }
            return null;
        }
    }

    private static long percentile(List<Long> sorted, int p) {
        int index = (int) Math.ceil(p / 100.0 * sorted.size()) - 1;
        return sorted.get(Math.max(0, Math.min(index, sorted.size() - 1)));
    }

    private static double ms(long nanos) {
        return nanos / 1e6;
    }
}
