package andrades.budgeting.application;

import andrades.budgeting.application.output.TransactionOutput;
import andrades.budgeting.domain.Category;
import andrades.budgeting.domain.TransactionRepository;
import andrades.budgeting.infrastructure.persistence.http.response.TransactionResponse;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.List;

@Service

public class ListTransactionsByCategoryUseCase {
    private final TransactionRepository transactionRepository;

    public ListTransactionsByCategoryUseCase(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Tool(name = "list-transaction",description = "Lista transações financeiras por categoria.")
    public List<TransactionOutput> execute(@ToolParam(description = "Categoria de uma transação.") Category category) {
        return transactionRepository.findAllByCategory(category)
                .stream()
                .map(TransactionOutput::from)
                .toList();
    }
}
