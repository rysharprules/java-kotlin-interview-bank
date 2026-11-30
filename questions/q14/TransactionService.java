import java.math.BigDecimal;
import java.util.List;
record Transaction(String customerId, BigDecimal amount) {}
public class TransactionService {
    static BigDecimal totalForCustomer(List<Transaction> transactions, String customerId) {
        // TODO: Sum valid transactions for this customer.
        return BigDecimal.ZERO;
    }
    public static void main(String[] args) {
        // Discuss nulls, currencies, scale/rounding, data size and testability.
    }
}