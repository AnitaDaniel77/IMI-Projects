import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

// cn-08: modernisation pattern 4, leave the legacy core alone and put a clean API in front
public class Cn08LegacyApiWrapper {

    // pretend this is 30-year-old core banking code nobody wants to touch
    static class LegacyCore {
        private final Map<String, Long> balancesInCents = new HashMap<>();

        LegacyCore() {
            balancesInCents.put("ACC1", 1234567L); // R12 345.67
            balancesInCents.put("ACC2", 50000L);   // R500.00
        }

        // old style: returns cents as zero-padded text
        String BAL_INQ(String acct) {
            return String.format("%010d", balancesInCents.getOrDefault(acct, 0L));
        }

        // old style: amount in cents as text, returns "00" ok or "51" not enough money
        String XFER(String fromAcct, String toAcct, String amtCents) {
            long amount = Long.parseLong(amtCents);
            if (balancesInCents.getOrDefault(fromAcct, 0L) < amount) {
                return "51";
            }
            balancesInCents.put(fromAcct, balancesInCents.get(fromAcct) - amount);
            balancesInCents.put(toAcct, balancesInCents.getOrDefault(toAcct, 0L) + amount);
            return "00";
        }
    }

    enum TransferResult { SUCCESS, INSUFFICIENT_FUNDS }

    // the modern API new apps use, it hides every legacy detail
    static class AccountApi {
        private final LegacyCore core;

        AccountApi(LegacyCore core) { this.core = core; }

        BigDecimal getBalance(String account) {
            long cents = Long.parseLong(core.BAL_INQ(account));
            return BigDecimal.valueOf(cents, 2); // cents to rand, two decimals
        }

        TransferResult transfer(String from, String to, BigDecimal amount) {
            String cents = amount.movePointRight(2).toBigInteger().toString(); // rand to cents text
            String code = core.XFER(from, to, cents);
            if (code.equals("00")) {
                return TransferResult.SUCCESS;
            }
            return TransferResult.INSUFFICIENT_FUNDS;
        }
    }

    public static void main(String[] args) {
        AccountApi api = new AccountApi(new LegacyCore());

        System.out.println("ACC1 balance: R" + api.getBalance("ACC1"));
        System.out.println("Transfer R1000 ACC1 to ACC2: " + api.transfer("ACC1", "ACC2", new BigDecimal("1000.00")));
        System.out.println("Transfer R5000 ACC2 to ACC1: " + api.transfer("ACC2", "ACC1", new BigDecimal("5000.00")));
        System.out.println("ACC1 balance now: R" + api.getBalance("ACC1"));
        System.out.println("ACC2 balance now: R" + api.getBalance("ACC2"));
    }
}