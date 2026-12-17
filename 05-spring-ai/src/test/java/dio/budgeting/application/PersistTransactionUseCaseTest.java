package dio.budgeting.application;

import dio.budgeting.application.input.PersistTransactionInput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PersistTransactionUseCaseTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private PersistTransactionUseCase useCase;

    @Test
    void shouldPersistValidTransaction() {
        var input = new PersistTransactionInput("  Mercado Central  ", 4590L, Category.GROCERIES);
        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var output = useCase.execute(input);

        assertNotNull(output.id());
        assertEquals("Mercado Central", output.description());
        assertEquals("GROCERIES", output.category());
        assertEquals(4590.0, output.value());
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void shouldRejectBlankDescription() {
        var input = new PersistTransactionInput("   ", 1000L, Category.GROCERIES);

        var ex = assertThrows(IllegalArgumentException.class, () -> useCase.execute(input));
        assertEquals("Descrição da transação é obrigatória.", ex.getMessage());
        verifyNoInteractions(transactionRepository);
    }

    @Test
    void shouldRejectNonPositiveAmount() {
        var input = new PersistTransactionInput("Farmácia", 0L, Category.PHARMA);

        var ex = assertThrows(IllegalArgumentException.class, () -> useCase.execute(input));
        assertEquals("Valor da transação deve ser maior que zero.", ex.getMessage());
        verifyNoInteractions(transactionRepository);
    }

    @Test
    void shouldRejectNullCategory() {
        var input = new PersistTransactionInput("Posto", 15000L, null);

        var ex = assertThrows(IllegalArgumentException.class, () -> useCase.execute(input));
        assertEquals("Categoria da transação é obrigatória.", ex.getMessage());
        verifyNoInteractions(transactionRepository);
    }
}
