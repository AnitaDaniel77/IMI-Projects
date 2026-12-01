import java.math.BigDecimal;

// cn-09: the three parts of an SOA service, contract, interface and implementation
public class Cn09SoaService {

    // CONTRACT: the agreed shape of the conversation, plus its rules
    record PaymentRequest(String account, BigDecimal amount) {
        PaymentRequest {
            if (account == null || account.isBlank()) {
                throw new IllegalArgumentException("Contract broken: account is required");
            }
            if (amount == null || amount.signum() <= 0) {
                throw new IllegalArgumentException("Contract broken: amount must be above zero");
            }
        }
    }

    record PaymentResponse(String status, String message) {
    }

    // INTERFACE: how a consumer asks the provider for work
    interface PaymentService {
        PaymentResponse pay(PaymentRequest request);
    }

    // IMPLEMENTATION: the provider's actual code, hidden from consumers
    static class CorePaymentService implements PaymentService {
        @Override
        public PaymentResponse pay(PaymentRequest request) {
            return new PaymentResponse("OK", "Paid R" + request.amount() + " from " + request.account());
        }
    }

    // two different consumers reuse the same service
    static void mobileApp(PaymentService service) {
        System.out.println("[mobile app] " + service.pay(new PaymentRequest("ACC1", new BigDecimal("250.00"))));
    }

    static void branchSystem(PaymentService service) {
        System.out.println("[branch]     " + service.pay(new PaymentRequest("ACC2", new BigDecimal("1200.00"))));
    }

    public static void main(String[] args) {
        PaymentService provider = new CorePaymentService();

        mobileApp(provider);
        branchSystem(provider);

        try {
            provider.pay(new PaymentRequest("ACC3", new BigDecimal("-5")));
        } catch (IllegalArgumentException e) {
            System.out.println("[rejected]   " + e.getMessage());
        }
    }
}