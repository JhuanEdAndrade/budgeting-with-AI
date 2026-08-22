package andrades.budgeting.application;

import andrades.budgeting.application.input.PersistTransactionInput;
import andrades.budgeting.application.output.TransactionOutput;
import andrades.budgeting.domain.Transaction;
import andrades.budgeting.domain.TransactionRepository;
import jakarta.validation.Valid;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

@Service

public class PersistTransactionUseCase {

    private final TransactionRepository transactionRepository;
    public PersistTransactionUseCase(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }



    @Tool(name = "persist-transaction",description = "Persiste uma nova transação financeira")
    public TransactionOutput execute(@Valid PersistTransactionInput input) {
        var transaction = transactionRepository.save(new Transaction(input.description(),
                input.amount(),
                input.category()));

        return TransactionOutput.from(transaction);
    }

}
