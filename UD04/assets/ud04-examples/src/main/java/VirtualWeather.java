import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** The requests of ParallelWeather with send() and one virtual thread per city. Section 2.6. */
public class VirtualWeather {

    // The same cities and helpers as ParallelWeather
    record City(String name, double latitude, double longitude) {
    }

    static final List<City> CITIES = List.of(
            new City("Alicante", 38.35, -0.48), new City("Valencia", 39.47, -0.38),
            new City("Castellón", 39.99, -0.05), new City("Madrid", 40.42, -3.70),
            new City("Barcelona", 41.39, 2.16));

    static final HttpClient client = HttpClient.newHttpClient();
    static final ObjectMapper json = new ObjectMapper();

    static HttpRequest requestFor(City c) {
        return HttpRequest.newBuilder(URI.create(String.format(Locale.ROOT,
                "https://api.open-meteo.com/v1/forecast?latitude=%.2f&longitude=%.2f&current=temperature_2m",
                c.latitude(), c.longitude()))).build();
    }

    static double temperature(String body) {
        try {
            JsonNode root = json.readTree(body);
            return root.path("current").path("temperature_2m").asDouble();
        } catch (Exception e) {
            throw new IllegalStateException("Invalid JSON", e);
        }
    }


    public static void main(String[] args) throws Exception {
        long start = System.nanoTime();
        try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<String>> results = new ArrayList<>();
            for (City c : CITIES) {
                results.add(pool.submit(() -> {                       // one virtual thread per city
                    HttpResponse<String> r = client.send(requestFor(c), HttpResponse.BodyHandlers.ofString());
                    return String.format(Locale.ROOT, "%-10s %5.1f °C", c.name(), temperature(r.body()));
                }));
            }
            for (Future<String> f : results) {
                System.out.println(f.get());
            }
        }
        System.out.printf("%d requests in %d ms%n", CITIES.size(), (System.nanoTime() - start) / 1_000_000);
    }
}
