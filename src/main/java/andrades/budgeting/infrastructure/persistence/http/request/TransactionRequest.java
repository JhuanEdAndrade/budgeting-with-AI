package andrades.budgeting.infrastructure.persistence.http.request;

import andrades.budgeting.application.input.PersistTransactionInput;
import andrades.budgeting.domain.Category;

public record TransactionRequest(String description, Category category, long amount) {
    public PersistTransactionInput toInput() {
        return new PersistTransactionInput(description, amount, category);
    }
}
