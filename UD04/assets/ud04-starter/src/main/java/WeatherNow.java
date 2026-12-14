import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class WeatherNow {

    public static void main(String[] args) throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();                       // (1)

        HttpRequest request = HttpRequest.newBuilder()                        // (2)
                .uri(URI.create("https://api.open-meteo.com/v1/forecast"
                        + "?latitude=38.40&longitude=-0.53&current=temperature_2m,wind_speed_10m"))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());   // (3)

        System.out.println("Status: " + response.statusCode());              // (4)
        System.out.println("Type: " + response.headers().firstValue("Content-Type").orElse("?"));
        System.out.println(response.body());
    }
}
