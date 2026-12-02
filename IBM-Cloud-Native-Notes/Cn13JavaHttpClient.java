import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

// cn-13: the same calls as curl, made from Java with the built-in HttpClient
public class Cn13JavaHttpClient {

    static final String BASE = "http://localhost:8080/products";
    static final HttpClient client = HttpClient.newHttpClient(); // one client, reused

    public static void main(String[] args) throws IOException, InterruptedException {
        // curl -X GET http://localhost:8080/products -H "Accept: application/json"
        HttpRequest get = HttpRequest.newBuilder(URI.create(BASE))
                .header("Accept", "application/json")
                .GET()
                .build();
        show("GET all", client.send(get, HttpResponse.BodyHandlers.ofString()));

        // curl -X POST -d "Keyboard,599.00" http://localhost:8080/products
        HttpRequest post = HttpRequest.newBuilder(URI.create(BASE))
                .POST(HttpRequest.BodyPublishers.ofString("Keyboard,599.00"))
                .build();
        show("POST", client.send(post, HttpResponse.BodyHandlers.ofString()));

        // curl -X DELETE http://localhost:8080/products/3
        HttpRequest delete = HttpRequest.newBuilder(URI.create(BASE + "/3"))
                .DELETE()
                .build();
        show("DELETE", client.send(delete, HttpResponse.BodyHandlers.ofString()));

        // curl -i http://localhost:8080/products/3, now gone
        HttpRequest getGone = HttpRequest.newBuilder(URI.create(BASE + "/3")).GET().build();
        show("GET deleted", client.send(getGone, HttpResponse.BodyHandlers.ofString()));
    }

    static void show(String label, HttpResponse<String> response) {
        System.out.println(label + " -> " + response.statusCode() + " " + response.body());
    }
}