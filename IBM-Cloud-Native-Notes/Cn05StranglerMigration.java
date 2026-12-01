import java.util.HashSet;
import java.util.Set;

// cn-05: strangler fig migration, a router moving features one at a time
public class Cn05StranglerMigration {

    // the old system still handles anything not yet moved
    static String legacyMonolith(String path) {
        return "[monolith] handled " + path;
    }

    // the new cloud native service
    static String newMicroservice(String path) {
        return "[microservice] handled " + path;
    }

    // the router: the only place that knows what has been migrated
    static class Router {
        Set<String> migrated = new HashSet<>();

        void migrate(String path) {
            migrated.add(path);
            System.out.println(">> " + path + " now goes to the new service");
        }

        String handle(String path) {
            if (migrated.contains(path)) {
                return newMicroservice(path);
            }
            return legacyMonolith(path);
        }
    }

    public static void main(String[] args) {
        Router router = new Router();
        String[] requests = {"/accounts", "/payments", "/cards"};

        System.out.println("Stage 1: nothing migrated yet");
        for (String path : requests) {
            System.out.println(router.handle(path));
        }

        System.out.println();
        router.migrate("/payments");
        System.out.println("Stage 2:");
        for (String path : requests) {
            System.out.println(router.handle(path));
        }

        System.out.println();
        router.migrate("/accounts");
        router.migrate("/cards");
        System.out.println("Stage 3: everything moved, the monolith can be switched off");
        for (String path : requests) {
            System.out.println(router.handle(path));
        }
    }
}