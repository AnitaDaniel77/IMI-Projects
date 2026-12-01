// cn-02: the same checkout built as a monolith and as separate services
public class Cn02MonolithVsMicroservices {

    // one class does everything, so one failure stops everything
    static class ShopMonolith {
        void checkout(String item, double amount, boolean emailDown) {
            System.out.println("Order saved: " + item);
            System.out.println("Payment taken: R" + amount);
            if (emailDown) {
                throw new RuntimeException("Email server down, whole checkout failed");
            }
            System.out.println("Email sent");
        }
    }

    // each service has one job
    static class OrderService {
        void save(String item) { System.out.println("[orders] saved " + item); }
    }

    static class PaymentService {
        void charge(double amount) { System.out.println("[payments] charged R" + amount); }
    }

    static class EmailService {
        boolean down;
        EmailService(boolean down) { this.down = down; }

        void send(String item) {
            if (down) {
                throw new RuntimeException("[email] service unavailable");
            }
            System.out.println("[email] receipt sent for " + item);
        }
    }

    public static void main(String[] args) {
        System.out.println("--- Monolith, email down ---");
        try {
            new ShopMonolith().checkout("Headphones", 1499.00, true);
        } catch (RuntimeException e) {
            System.out.println("Checkout failed: " + e.getMessage());
        }

        System.out.println();
        System.out.println("--- Microservices, email down ---");
        OrderService orders = new OrderService();
        PaymentService payments = new PaymentService();
        EmailService email = new EmailService(true);

        orders.save("Headphones");
        payments.charge(1499.00);
        try {
            email.send("Headphones");
        } catch (RuntimeException e) {
            System.out.println(e.getMessage() + ", receipt will be retried later"); // only this part fails
        }
        System.out.println("Customer still got their order");
    }
}