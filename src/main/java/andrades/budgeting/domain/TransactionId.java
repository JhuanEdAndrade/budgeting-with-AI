package andrades.budgeting.domain;

import java.util.UUID;

public record TransactionId(UUID transactionId) {
    public TransactionId() {
        this(UUID.randomUUID());
    }
}
