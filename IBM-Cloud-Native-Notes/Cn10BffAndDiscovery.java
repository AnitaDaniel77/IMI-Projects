import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// cn-10: service discovery with health checks, and two Backends for Frontends
public class Cn10BffAndDiscovery {

    // one running copy of a service
    static class Instance {
        String address;
        boolean healthy = true;

        Instance(String address) { this.address = address; }
    }

    // the registry: who is running, where, and are they healthy
    static class ServiceRegistry {
        private final Map<String, List<Instance>> services = new HashMap<>();
        private int turn = 0; // for round robin

        void register(String service, String address) {
            services.putIfAbsent(service, new ArrayList<>());
            services.get(service).add(new Instance(address));
            System.out.println("registered " + service + " at " + address);
        }

        void markDown(String service, String address) {
            for (Instance i : services.get(service)) {
                if (i.address.equals(address)) {
                    i.healthy = false;
                    System.out.println("health check failed: " + address + " marked DOWN");
                }
            }
        }

        // returns the next healthy instance, taking turns
        String lookup(String service) {
            List<Instance> healthy = new ArrayList<>();
            for (Instance i : services.get(service)) {
                if (i.healthy) {
                    healthy.add(i);
                }
            }
            if (healthy.isEmpty()) {
                throw new IllegalStateException("No healthy instance of " + service);
            }
            Instance chosen = healthy.get(turn % healthy.size());
            turn++;
            return chosen.address;
        }
    }

    // the shared account service both BFFs call
    static Map<String, String> fetchAccount(String address) {
        Map<String, String> account = new HashMap<>();
        account.put("name", "Anita Daniel");
        account.put("balance", "R12 345.67");
        account.put("recent", "Checkers R450, Uber R89, Salary +R15 000, Netflix R199, Vodacom R299");
        account.put("branch", "Edenvale");
        account.put("servedBy", address);
        return account;
    }

    // mobile BFF: small screen, only the essentials
    static String mobileBff(ServiceRegistry registry) {
        Map<String, String> a = fetchAccount(registry.lookup("account-service"));
        return "[mobile] " + a.get("name") + " | " + a.get("balance") + " (via " + a.get("servedBy") + ")";
    }

    // web BFF: big screen, the full picture
    static String webBff(ServiceRegistry registry) {
        Map<String, String> a = fetchAccount(registry.lookup("account-service"));
        return "[web] " + a.get("name") + " | " + a.get("balance") + " | branch " + a.get("branch")
                + "\n      recent: " + a.get("recent") + " (via " + a.get("servedBy") + ")";
    }

    public static void main(String[] args) {
        ServiceRegistry registry = new ServiceRegistry();
        registry.register("account-service", "10.0.0.1:8081");
        registry.register("account-service", "10.0.0.2:8082");
        registry.register("account-service", "10.0.0.3:8083");
        System.out.println();

        System.out.println(mobileBff(registry));
        System.out.println(webBff(registry));
        System.out.println();

        registry.markDown("account-service", "10.0.0.2:8082");
        System.out.println(mobileBff(registry));
        System.out.println(mobileBff(registry));
        System.out.println(webBff(registry)); // never lands on the DOWN instance
    }
}