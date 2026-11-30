import java.util.List;

public class TransactionSummary {

    record Transaction(String description, int amountInPence, Status status) {}
    enum Status { COMPLETED, PENDING, FAILED }

    /**
     * Return descriptions for valid completed transactions:
     * - status must be COMPLETED
     * - amount must be positive
     * - description is trimmed and uppercased
     * - original order is preserved
     *
     * Decide and document how null input and null elements are handled.
     */
    static List<String> summarise(List<Transaction> transactions) {
        // TODO: implement
        return List.of();
    }

    public static void main(String[] args) {
        var transactions = List.of(
            new Transaction(" coffee ", 350, Status.COMPLETED),
            new Transaction("Rent", 90000, Status.COMPLETED),
            new Transaction("Refund", -500, Status.COMPLETED),
            new Transaction("Pending payment", 1200, Status.PENDING)
        );

        System.out.println(summarise(transactions));
        // Expected: [COFFEE, RENT]
    }
}
