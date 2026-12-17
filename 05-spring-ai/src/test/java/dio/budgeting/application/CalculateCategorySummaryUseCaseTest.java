package dio.budgeting.application;

import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CalculateCategorySummaryUseCaseTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private CalculateCategorySummaryUseCase useCase;

    @Test
    void shouldCalculateCountAndTotalForCategory() {
        when(transactionRepository.findAllByCategory(Category.PHARMA)).thenReturn(List.of(
                new Transaction("Remédio", 2500L, Category.PHARMA),
                new Transaction("Vitamina", 3500L, Category.PHARMA)
        ));

        var summary = useCase.execute(Category.PHARMA);

        assertEquals(Category.PHARMA, summary.category());
        assertEquals(2, summary.transactionCount());
        assertEquals(6000L, summary.totalAmountInCents());
    }

    @Test
    void shouldReturnZeroWhenCategoryHasNoTransactions() {
        when(transactionRepository.findAllByCategory(Category.AUTO)).thenReturn(List.of());

        var summary = useCase.execute(Category.AUTO);

        assertEquals(Category.AUTO, summary.category());
        assertEquals(0, summary.transactionCount());
        assertEquals(0L, summary.totalAmountInCents());
    }

    @Test
    void shouldRejectNullCategory() {
        var ex = assertThrows(IllegalArgumentException.class, () -> useCase.execute(null));
        assertEquals("Categoria é obrigatória para calcular o resumo.", ex.getMessage());
    }
}
