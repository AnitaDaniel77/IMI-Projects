import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

// cn-11: a REST API with no Spring, so the HTTP rules are visible
public class Cn11PlainRestApi {

    record Product(long id, String name, BigDecimal price) {
        String toJson() {
            return "{\"id\":" + id + ",\"name\":\"" + name + "\",\"price\":" + price + "}";
        }
    }

    static final Map<Long, Product> products = new LinkedHashMap<>();
    static long nextId = 1;

    public static void main(String[] args) throws IOException {
        products.put(nextId, new Product(nextId++, "Wireless Mouse", new BigDecimal("249.99")));
        products.put(nextId, new Product(nextId++, "Desk Lamp", new BigDecimal("399.00")));

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/products", Cn11PlainRestApi::handle); // one context, we route inside
        server.start();
        System.out.println("REST API on http://localhost:8080/products");
    }

    static void handle(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        String[] parts = ex.getRequestURI().getPath().split("/"); // "", "products", maybe an id

        if (parts.length == 2) { // /products
            if (method.equals("GET")) {
                StringBuilder json = new StringBuilder("[");
                for (Product p : products.values()) {
                    if (json.length() > 1) json.append(",");
                    json.append(p.toJson());
                }
                send(ex, 200, json.append("]").toString());
            } else if (method.equals("POST")) {
                Product p = fromBody(nextId++, ex);
                products.put(p.id(), p);
                send(ex, 201, p.toJson()); // 201 Created
            } else {
                send(ex, 405, "{\"error\":\"method not allowed\"}");
            }
            return;
        }

        long id = Long.parseLong(parts[2]); // /products/{id}
        if (!products.containsKey(id)) {
            send(ex, 404, "{\"error\":\"product " + id + " not found\"}");
            return;
        }

        switch (method) {
            case "GET" -> send(ex, 200, products.get(id).toJson());
            case "PUT" -> {
                Product updated = fromBody(id, ex);
                products.put(id, updated);
                send(ex, 200, updated.toJson());
            }
            case "DELETE" -> {
                products.remove(id);
                send(ex, 204, "");
            }
            default -> send(ex, 405, "{\"error\":\"method not allowed\"}");
        }
    }

    // body is plain text "name,price" to keep this simple
    static Product fromBody(long id, HttpExchange ex) throws IOException {
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8).trim();
        String[] fields = body.split(",");
        return new Product(id, fields[0].trim(), new BigDecimal(fields[1].trim()));
    }

    static void send(HttpExchange ex, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json");
        ex.sendResponseHeaders(status, status == 204 ? -1 : bytes.length); // -1 means no body
        try (OutputStream out = ex.getResponseBody()) {
            out.write(bytes);
        }
    }
}