package dio.budgeting.application;

import dio.budgeting.application.output.CategorySummaryOutput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

@Service
public class CalculateCategorySummaryUseCase {
    private final TransactionRepository transactionRepository;

    public CalculateCategorySummaryUseCase(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Tool(name = "calculate-category-summary",
          description = "Calcula a quantidade e o valor total em centavos das transações de uma categoria")
    public CategorySummaryOutput execute(@ToolParam(description = "Categoria de uma transação") Category category) {
        if (category == null) {
            throw new IllegalArgumentException("Categoria é obrigatória para calcular o resumo.");
        }
        var transactions = transactionRepository.findAllByCategory(category);
        long totalAmountInCents = transactions.stream()
                .mapToLong(Transaction::getAmount)
                .sum();
        return new CategorySummaryOutput(category, transactions.size(), totalAmountInCents);
    }
}
