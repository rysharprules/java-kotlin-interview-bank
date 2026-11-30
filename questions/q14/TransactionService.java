import java.util.List;

record Transaction(String customerId, String description) {}

interface TransactionRepository {
    List<Transaction> findForCustomer(String customerId);
}

public class TransactionService {
    private final TransactionRepository repository;

    public TransactionService(TransactionRepository repository) {
        this.repository = repository;
    }

    List<Transaction> transactionsFor(String customerId) {
        return repository.findForCustomer(customerId);
    }

    // How would you test this service without connecting to a real database?
}
