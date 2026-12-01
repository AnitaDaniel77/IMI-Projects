import java.math.BigDecimal;
import java.math.RoundingMode;

// cn-03: rapid elasticity and measured service in one small simulation
public class Cn03ElasticBilling {

    static final int REQUESTS_PER_SERVER = 1000; // one server handles this many per hour
    static final BigDecimal RATE_PER_SERVER_HOUR = new BigDecimal("2.50"); // rand per server per hour

    public static void main(String[] args) {
        // requests per hour across one day, quiet at night, busy at lunch and evening
        int[] requestsPerHour = {
                200, 150, 100, 100, 150, 400, 900, 2500, 4000, 3500, 3000, 4500,
                6000, 5000, 3500, 3000, 3500, 4500, 5500, 4000, 2500, 1500, 800, 400
        };

        BigDecimal elasticBill = BigDecimal.ZERO;
        int busiest = 0;

        for (int hour = 0; hour < requestsPerHour.length; hour++) {
            int servers = serversNeeded(requestsPerHour[hour]);
            busiest = Math.max(busiest, servers); // remember the peak
            BigDecimal cost = RATE_PER_SERVER_HOUR.multiply(BigDecimal.valueOf(servers));
            elasticBill = elasticBill.add(cost);
            System.out.println(String.format("%02d:00  %5d requests  %d server(s)  R%s",
                    hour, requestsPerHour[hour], servers, cost));
        }

        // without elasticity you'd keep peak capacity running all day
        BigDecimal fixedBill = RATE_PER_SERVER_HOUR
                .multiply(BigDecimal.valueOf(busiest))
                .multiply(BigDecimal.valueOf(requestsPerHour.length));

        System.out.println();
        System.out.println("Elastic (pay for what you use): R" + elasticBill.setScale(2, RoundingMode.HALF_UP));
        System.out.println("Fixed at peak (" + busiest + " servers all day): R" + fixedBill.setScale(2, RoundingMode.HALF_UP));
        System.out.println("Saved: R" + fixedBill.subtract(elasticBill).setScale(2, RoundingMode.HALF_UP));
    }

    // rounds up, and never fewer than one server
    static int serversNeeded(int requests) {
        int servers = (requests + REQUESTS_PER_SERVER - 1) / REQUESTS_PER_SERVER;
        return Math.max(servers, 1);
    }
}