import com.fasterxml.jackson.annotation.JsonProperty;
import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

public class WeatherApp extends Application {

    // Not in the notes. Run this main() to start the window from IntelliJ IDEA (or use "mvn javafx:run").
    // It is in a class that does not extend Application: if the main class extends Application, Java
    // asks for JavaFX as modules and stops with "JavaFX runtime components are missing".
    public static class Launcher {
        public static void main(String[] args) {
            Application.launch(WeatherApp.class, args);
        }
    }

    // The records of the answers (WeatherJson and the solution of Exercise 1). ApiClient ignores the unknown fields
    record Place(String name, String country, double latitude, double longitude) {
    }

    record Places(List<Place> results) {
    }

    record Current(@JsonProperty("temperature_2m") double temperature) {
    }

    record Forecast(Current current) {
    }

    private final ApiClient geocoding = new ApiClient("https://geocoding-api.open-meteo.com/v1");
    private final ApiClient weather = new ApiClient("https://api.open-meteo.com/v1");

    @Override
    public void start(Stage stage) {
        TextField town = new TextField("Alicante");
        Button search = new Button("Search");
        Label result = new Label("Write a town and press Search");

        search.setOnAction(e -> {
            String name = town.getText();                                // read the interface in the FX thread
            Task<String> task = new Task<>() {
                @Override
                protected String call() throws Exception {               // (1) runs in another thread
                    return currentWeather(name);
                }
            };
            task.setOnSucceeded(ev -> result.setText(task.getValue()));  // (2) these run in the FX thread
            task.setOnFailed(ev -> result.setText("Error: " + task.getException().getMessage()));
            search.disableProperty().bind(task.runningProperty());       // (3)
            Thread.ofVirtual().start(task);
        });

        VBox root = new VBox(10, new HBox(10, town, search), result);
        root.setPadding(new Insets(15));
        stage.setScene(new Scene(root, 380, 110));
        stage.setTitle("Weather");
        stage.show();
    }

    /** Two requests: the coordinates of the town, and then its weather. */
    private String currentWeather(String town) throws Exception {
        Places places = geocoding.get("/search?count=1&name="
                + URLEncoder.encode(town, StandardCharsets.UTF_8), Places.class);
        if (places.results() == null || places.results().isEmpty()) {
            return "Town not found: " + town;
        }
        Place p = places.results().getFirst();
        Forecast f = weather.get(String.format(Locale.ROOT,
                "/forecast?latitude=%.4f&longitude=%.4f&current=temperature_2m",
                p.latitude(), p.longitude()), Forecast.class);
        return p.name() + " (" + p.country() + "): " + f.current().temperature() + " °C";
    }
}
