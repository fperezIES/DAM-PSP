import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class WeatherJson {

    @JsonIgnoreProperties(ignoreUnknown = true)                          // (1)
    record Current(String time,
                   @JsonProperty("temperature_2m") double temperature,   // (2)
                   @JsonProperty("wind_speed_10m") double windSpeed) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Forecast(double latitude, double longitude, Current current) { // (3)
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder(URI.create("https://api.open-meteo.com/v1/forecast"
                        + "?latitude=38.40&longitude=-0.53&current=temperature_2m,wind_speed_10m"))
                .header("Accept", "application/json")
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        ObjectMapper json = new ObjectMapper();                           // (4)
        Forecast forecast = json.readValue(response.body(), Forecast.class);
        System.out.printf("At %s: %.1f °C, wind %.1f km/h%n", forecast.current().time(),
                forecast.current().temperature(), forecast.current().windSpeed());
    }
}
