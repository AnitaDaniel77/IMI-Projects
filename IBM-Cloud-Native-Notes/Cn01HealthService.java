import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

// cn-01: a tiny microservice with a health check, plain Java, no Spring
public class Cn01HealthService {

    public static void main(String[] args) throws IOException {
        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0); // web server built into the JDK

        server.createContext("/health", exchange -> reply(exchange, "{\"status\":\"UP\"}"));
        server.createContext("/hello", exchange -> reply(exchange, "{\"message\":\"Hello from my first microservice\"}"));

        server.start();
        System.out.println("Running on http://localhost:" + port + " (try /health)");
    }

    // sends a 200 response with a JSON body
    private static void reply(HttpExchange exchange, String json) throws IOException {
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, body.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(body);
        }
    }
}