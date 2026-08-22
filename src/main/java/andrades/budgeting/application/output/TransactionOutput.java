package andrades.budgeting.application.output;

import andrades.budgeting.domain.Category;
import andrades.budgeting.domain.Transaction;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record TransactionOutput(String id, String description, Category category, double value) {

    public static TransactionOutput from(Transaction transaction) {
        return new TransactionOutput(transaction.getId().transactionId().toString(),
                transaction.getDescription(),
                transaction.getCategory(),
                BigDecimal.valueOf(transaction.getAmount()).setScale(2, RoundingMode.HALF_UP).doubleValue());
    }
}
