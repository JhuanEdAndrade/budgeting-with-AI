package andrades.budgeting.infrastructure.persistence.http.response;

import andrades.budgeting.application.output.TransactionOutput;
import andrades.budgeting.domain.Category;

public record TransactionResponse(String id, String description, Category category, double amount) {
    public static TransactionResponse from(TransactionOutput output) {
        return new TransactionResponse(output.id(), output.description(), output.category(), output.value());
    }
}
