public class Main {

    public static void main(String[] args) {
        System.out.println("Starting payment demo...");

        // Change these values to demo different scenarios
        String from = "Alice";
        String to = "bob";
        double amount = 100;
        String method = "CARD";

        processPayment(from, to, amount, method);

        System.out.println("Payment processed successfully.");

        // Second call: invalid data — assert fires in dev/staging, silent in prod
        String from2 = "Charlie";
        String to2 = "Charlie";  // same as from — violates invariant
        double amount2 = -50;    // negative amount — violates invariant
        String method2 = "CASH"; // unsupported method — violates invariant

        System.out.println("\nAttempting second payment (invalid data)...");
        processPayment(from2, to2, amount2, method2);
        System.out.println("Second payment processed (assertions were off).");
    }

    static void processPayment(String from, String to, double amount, String method) {

        // Internal invariants (developer assumptions)
        assert from != null && !from.isEmpty() : "fromAccount must not be empty";
        assert to != null && !to.isEmpty() : "toAccount must not be empty";
        assert !from.equals(to) : "from and to accounts must be different";

        assert amount > 0 : "amount must be positive";

        assert method != null : "payment method must not be null";
        assert method.equals("CARD") || method.equals("BANK") || method.equals("WALLET")
                : "unsupported payment method: " + method;

        // Simulate processing
        System.out.printf("Transferring %.2f from %s to %s via %s%n",
                amount, from, to, method);
    }
}
