import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// cn-04: why stateless services survive a server going down and stateful ones don't
public class Cn04StatefulVsStateless {

    // stateful: each server keeps carts in its own memory
    static class StatefulServer {
        String name;
        Map<String, List<String>> carts = new HashMap<>();

        StatefulServer(String name) { this.name = name; }

        void addToCart(String customer, String item) {
            carts.putIfAbsent(customer, new ArrayList<>());
            carts.get(customer).add(item);
            log(name, customer, "added " + item);
        }

        List<String> viewCart(String customer) {
            return carts.getOrDefault(customer, new ArrayList<>());
        }
    }

    // stateless: servers keep nothing, they read and write a shared store
    static class StatelessServer {
        String name;
        Map<String, List<String>> sharedStore; // stands in for a database or cache

        StatelessServer(String name, Map<String, List<String>> sharedStore) {
            this.name = name;
            this.sharedStore = sharedStore;
        }

        void addToCart(String customer, String item) {
            sharedStore.putIfAbsent(customer, new ArrayList<>());
            sharedStore.get(customer).add(item);
            log(name, customer, "added " + item);
        }

        List<String> viewCart(String customer) {
            return sharedStore.getOrDefault(customer, new ArrayList<>());
        }
    }

    // one standard log line format for every service
    static void log(String service, String customer, String event) {
        System.out.println("service=" + service + " customer=" + customer + " event=\"" + event + "\"");
    }

    public static void main(String[] args) {
        System.out.println("--- Stateful ---");
        StatefulServer a = new StatefulServer("server-A");
        StatefulServer b = new StatefulServer("server-B");
        a.addToCart("anita", "Headphones");
        System.out.println("server-A goes down, load balancer sends anita to server-B");
        System.out.println("Cart on server-B: " + b.viewCart("anita")); // empty, the cart died with A

        System.out.println();
        System.out.println("--- Stateless ---");
        Map<String, List<String>> store = new HashMap<>();
        StatelessServer c = new StatelessServer("server-C", store);
        StatelessServer d = new StatelessServer("server-D", store);
        c.addToCart("anita", "Headphones");
        System.out.println("server-C goes down, load balancer sends anita to server-D");
        System.out.println("Cart on server-D: " + d.viewCart("anita")); // still there
    }
}