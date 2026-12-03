import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// SME 3 Dec: rules, audit trail per transaction, idempotency and provider fallback
public class SmeObservabilityDemo {

    enum Status { RECEIVED, ROUTED, PENDING_APPROVAL, APPROVED, PAID_OUT, PENDING_INVESTIGATION, REJECTED }

    record PaymentRequest(String idempotencyKey, String txId, BigDecimal amount, boolean international) {
    }

    // a provider can be switched off to simulate an outage
    static class Provider {
        final String name;
        boolean available = true;
        boolean confirms = true; // false = never sends the approval back

        Provider(String name) { this.name = name; }
    }

    // one line per status change, tagged with the transaction id
    static class AuditLog {
        final List<String> lines = new ArrayList<>();

        void record(String txId, Status from, Status to, String note) {
            String line = "ts=" + Instant.now() + " txId=" + txId + " from=" + from + " to=" + to + " note=\"" + note + "\"";
            lines.add(line);
            System.out.println(line);
        }

        void printTrail(String txId) {
            System.out.println("--- audit trail for " + txId + " ---");
            for (String line : lines) {
                if (line.contains("txId=" + txId + " ")) {
                    System.out.println(line);
                }
            }
        }
    }

    // strategy: each rule decides if it applies and which provider it wants
    interface RoutingRule {
        String name();
        boolean matches(PaymentRequest request);
        String preferredProvider();
    }

    // international payments go to Standard Bank (declared, not assumed)
    static class InternationalRule implements RoutingRule {
        public String name() { return "INTERNATIONAL"; }
        public boolean matches(PaymentRequest r) { return r.international(); }
        public String preferredProvider() { return "Standard Bank"; }
    }

    // local payments under R500 go to the wallet provider
    static class SmallLocalRule implements RoutingRule {
        static final BigDecimal LIMIT = new BigDecimal("500.00");
        public String name() { return "SMALL_LOCAL"; }
        public boolean matches(PaymentRequest r) { return !r.international() && r.amount().compareTo(LIMIT) < 0; }
        public String preferredProvider() { return "Wallet"; }
    }

    // everything else local goes to FNB
    static class LocalRule implements RoutingRule {
        public String name() { return "LOCAL"; }
        public boolean matches(PaymentRequest r) { return !r.international(); }
        public String preferredProvider() { return "FNB"; }
    }

    static class PaymentService {
        final List<RoutingRule> rules = new ArrayList<>(); // checked in this order
        final Map<String, Provider> providers = new HashMap<>();
        final String fallbackProvider = "Capitec";
        final Map<String, Status> processed = new HashMap<>(); // idempotency key -> final status
        final AuditLog audit = new AuditLog();

        Status pay(PaymentRequest request) {
            // idempotency: same key again, same answer, nothing paid twice
            if (processed.containsKey(request.idempotencyKey())) {
                Status earlier = processed.get(request.idempotencyKey());
                System.out.println("duplicate key=" + request.idempotencyKey() + ", already " + earlier + ", not paying again");
                return earlier;
            }

            audit.record(request.txId(), null, Status.RECEIVED, "request accepted");

            Provider provider = null;
            for (RoutingRule rule : rules) {
                if (rule.matches(request)) {
                    Provider preferred = providers.get(rule.preferredProvider());
                    if (preferred.available) {
                        provider = preferred;
                        audit.record(request.txId(), Status.RECEIVED, Status.ROUTED, "rule=" + rule.name() + " provider=" + preferred.name);
                    } else {
                        Provider fallback = providers.get(fallbackProvider);
                        if (fallback.available) {
                            provider = fallback;
                            audit.record(request.txId(), Status.RECEIVED, Status.ROUTED,
                                    "rule=" + rule.name() + " " + preferred.name + " down, fallback=" + fallback.name);
                        }
                    }
                    break; // first matching rule wins, by declared order
                }
            }

            if (provider == null) {
                audit.record(request.txId(), Status.RECEIVED, Status.REJECTED, "no available provider");
                processed.put(request.idempotencyKey(), Status.REJECTED);
                return Status.REJECTED;
            }

            audit.record(request.txId(), Status.ROUTED, Status.PENDING_APPROVAL, "sent to " + provider.name);

            Status result;
            if (provider.confirms) {
                audit.record(request.txId(), Status.PENDING_APPROVAL, Status.APPROVED, provider.name + " confirmed");
                audit.record(request.txId(), Status.APPROVED, Status.PAID_OUT, "funds released");
                result = Status.PAID_OUT;
            } else {
                audit.record(request.txId(), Status.PENDING_APPROVAL, Status.PENDING_INVESTIGATION,
                        "no confirmation from " + provider.name + " within 3 min window");
                result = Status.PENDING_INVESTIGATION;
            }
            processed.put(request.idempotencyKey(), result);
            return result;
        }
    }

    public static void main(String[] args) {
        PaymentService service = new PaymentService();
        service.rules.add(new InternationalRule());
        service.rules.add(new SmallLocalRule());
        service.rules.add(new LocalRule());
        for (String name : new String[] {"Standard Bank", "Wallet", "FNB", "Capitec"}) {
            service.providers.put(name, new Provider(name));
        }

        System.out.println("== 1. small local payment ==");
        service.pay(new PaymentRequest("key-1", "TX-1", new BigDecimal("250.00"), false));

        System.out.println();
        System.out.println("== 2. impatient customer presses retry three times ==");
        PaymentRequest bigOne = new PaymentRequest("key-2", "TX-2", new BigDecimal("30000.00"), false);
        service.pay(bigOne);
        service.pay(bigOne);
        service.pay(bigOne);

        System.out.println();
        System.out.println("== 3. FNB is down, fallback to Capitec ==");
        service.providers.get("FNB").available = false;
        service.pay(new PaymentRequest("key-3", "TX-3", new BigDecimal("1200.00"), false));

        System.out.println();
        System.out.println("== 4. provider never confirms (the Binance story) ==");
        service.providers.get("Standard Bank").confirms = false;
        service.pay(new PaymentRequest("key-4", "TX-4", new BigDecimal("5000.00"), true));

        System.out.println();
        service.audit.printTrail("TX-4"); // what you'd show when the provider says "your system is broken"
    }
}