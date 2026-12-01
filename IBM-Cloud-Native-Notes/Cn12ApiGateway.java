import java.util.HashMap;
import java.util.Map;
import java.util.Set;

// cn-12: a mini API gateway with auth, rate limiting and aggregation
public class Cn12ApiGateway {

    // backend services the client never calls directly
    static String productService(String id) {
        return "\"name\":\"Wireless Mouse\",\"price\":249.99";
    }

    static String inventoryService(String id) {
        return "\"inStock\":42";
    }

    static String orderService() {
        return "{\"order\":\"created\"}";
    }

    static class Gateway {
        private final Set<String> validKeys = Set.of("app-key-123", "web-key-456");
        private final Map<String, Integer> requestCounts = new HashMap<>();
        private final int limitPerWindow = 3;

        String handle(String apiKey, String path) {
            // 1. authentication
            if (!validKeys.contains(apiKey)) {
                return "401 Unauthorised";
            }

            // 2. rate limiting per client
            int count = requestCounts.getOrDefault(apiKey, 0) + 1;
            requestCounts.put(apiKey, count);
            if (count > limitPerWindow) {
                return "429 Too Many Requests";
            }

            // 3. routing and aggregation
            if (path.startsWith("/product-page/")) {
                String id = path.substring("/product-page/".length());
                return "200 {" + productService(id) + "," + inventoryService(id) + "}"; // two services, one trip
            }
            if (path.equals("/orders")) {
                return "200 " + orderService();
            }
            return "404 Not Found";
        }

        // a new time window starts, counters reset
        void resetWindow() {
            requestCounts.clear();
        }
    }

    public static void main(String[] args) {
        Gateway gateway = new Gateway();

        System.out.println("unknown key:  " + gateway.handle("stolen-key", "/orders"));
        System.out.println("product page: " + gateway.handle("app-key-123", "/product-page/7"));
        System.out.println("order:        " + gateway.handle("app-key-123", "/orders"));
        System.out.println("bad path:     " + gateway.handle("app-key-123", "/admin"));
        System.out.println("4th request:  " + gateway.handle("app-key-123", "/orders")); // over the limit
        System.out.println("other client: " + gateway.handle("web-key-456", "/orders")); // own limit

        gateway.resetWindow();
        System.out.println("next window:  " + gateway.handle("app-key-123", "/orders"));
    }
}