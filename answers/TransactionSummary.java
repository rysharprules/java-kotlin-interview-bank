import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class TransactionSummary {
    record Transaction(String description, int amountInPence, Status status) {}
    enum Status { COMPLETED, PENDING, FAILED }

    static List<String> summarise(List<Transaction> transactions) {
        if (transactions == null) return List.of();

        return transactions.stream()
            .filter(Objects::nonNull)
            .filter(t -> t.status() == Status.COMPLETED)
            .filter(t -> t.amountInPence() > 0)
            .map(Transaction::description)
            .filter(Objects::nonNull)
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .map(s -> s.toUpperCase(Locale.ROOT))
            .toList();
    }

    public static void main(String[] args) {
        var input = List.of(
            new Transaction(" coffee ", 350, Status.COMPLETED),
            new Transaction("Rent", 90000, Status.COMPLETED),
            new Transaction("Refund", -500, Status.COMPLETED),
            new Transaction("Pending payment", 1200, Status.PENDING)
        );
        System.out.println(summarise(input)); // [COFFEE, RENT]
    }
}
