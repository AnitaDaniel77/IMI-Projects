import java.util.LinkedHashMap;
import java.util.Map;

// cn-06: CNCF maturity levels as an enum, and my progress on the trail map
public class Cn06CncfTrailMap {

    // lowest to highest, in the order CNCF uses
    enum Maturity {
        SANDBOX, INCUBATING, GRADUATED;

        // moves up one level, graduated stays graduated
        Maturity promote() {
            if (this == GRADUATED) {
                return GRADUATED;
            }
            return values()[ordinal() + 1];
        }
    }

    public static void main(String[] args) {
        Maturity project = Maturity.SANDBOX;
        System.out.println("New project starts at " + project);
        project = project.promote();
        System.out.println("After proving adoption: " + project);
        project = project.promote();
        System.out.println("After long, reliable production use: " + project);
        System.out.println();

        // trail map in order, value is where I've used it, or null if not yet
        Map<String, String> trail = new LinkedHashMap<>(); // keeps insertion order
        trail.put("Containerisation", "Fraud Rule Engine Dockerfile");
        trail.put("CI/CD", "GitHub Actions in the Fraud Rule Engine");
        trail.put("Orchestration and application definition", null);
        trail.put("Observability and analysis", "Spring Boot Actuator health checks");
        trail.put("Service proxy, discovery and mesh", null);
        trail.put("Networking, policy and security", null);
        trail.put("Distributed database and storage", null);
        trail.put("Streaming and messaging", null);
        trail.put("Container registry and runtime", null);
        trail.put("Software distribution", null);

        int step = 1;
        int done = 0;
        for (Map.Entry<String, String> entry : trail.entrySet()) {
            if (entry.getValue() != null) {
                System.out.println(step + ". [done]    " + entry.getKey() + " (" + entry.getValue() + ")");
                done++;
            } else {
                System.out.println(step + ". [not yet] " + entry.getKey());
            }
            step++;
        }
        System.out.println();
        System.out.println("Trail progress: " + done + " of " + trail.size());
    }
}