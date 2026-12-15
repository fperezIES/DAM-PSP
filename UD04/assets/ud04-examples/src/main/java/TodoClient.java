import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class TodoClient {

    record Todo(long id, long userId, String title, boolean completed) {
    }

    record NewTodo(long userId, String title, boolean completed) {             // (1)
    }

    private static final String BASE = "https://jsonplaceholder.typicode.com";

    public static void main(String[] args) throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();
        ObjectMapper json = new ObjectMapper();

        // POST: create
        String body = json.writeValueAsString(new NewTodo(1, "Study PSP", false));
        HttpRequest post = HttpRequest.newBuilder(URI.create(BASE + "/todos"))
                .header("Content-Type", "application/json")                       // (2)
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))                  // (3)
                .build();
        HttpResponse<String> created = client.send(post, HttpResponse.BodyHandlers.ofString());
        Todo saved = json.readValue(created.body(), Todo.class);
        System.out.println(created.statusCode() + ", new id: " + saved.id());

        // PUT: replace
        String done = json.writeValueAsString(new Todo(1, 1, "Study PSP", true));
        HttpRequest put = HttpRequest.newBuilder(URI.create(BASE + "/todos/1"))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(done))
                .build();
        System.out.println(client.send(put, HttpResponse.BodyHandlers.ofString()).statusCode());

        // DELETE
        HttpRequest delete = HttpRequest.newBuilder(URI.create(BASE + "/todos/1")).DELETE().build();
        System.out.println(client.send(delete, HttpResponse.BodyHandlers.discarding()).statusCode()); // (4)
    }
}
