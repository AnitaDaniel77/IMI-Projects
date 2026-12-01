// cn-07: a simple hybrid cloud policy deciding where each workload runs
public class Cn07HybridPlacement {

    enum CloudType {
        PUBLIC("vendor secures hardware, scales on demand"),
        HOSTED_PRIVATE("vendor runs it, but only for us"),
        ON_PREM_PRIVATE("we own it, maximum control");

        final String note;

        CloudType(String note) { this.note = note; }
    }

    // one piece of the system that needs a home
    static class Workload {
        String name;
        boolean sensitiveData;
        boolean spikyTraffic;

        Workload(String name, boolean sensitiveData, boolean spikyTraffic) {
            this.name = name;
            this.sensitiveData = sensitiveData;
            this.spikyTraffic = spikyTraffic;
        }
    }

    // the policy, checked in this order on purpose: data rules come first
    static CloudType place(Workload w) {
        if (w.sensitiveData) {
            return CloudType.ON_PREM_PRIVATE; // regulations beat cost
        }
        if (w.spikyTraffic) {
            return CloudType.PUBLIC; // pay for peaks only when they happen
        }
        return CloudType.HOSTED_PRIVATE;
    }

    public static void main(String[] args) {
        Workload[] workloads = {
                new Workload("Customer account records", true, false),
                new Workload("Marketing website", false, true),
                new Workload("Month-end salary payments", true, true),
                new Workload("Internal staff training portal", false, false)
        };

        for (Workload w : workloads) {
            CloudType where = place(w);
            System.out.println(w.name + " -> " + where + " (" + where.note + ")");
        }
    }
}