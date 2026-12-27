package dio.budgeting.application;

import dio.budgeting.application.input.PersistTransactionInput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import dio.budgeting.domain.TransactionType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PersistTransactionUseCaseTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private PersistTransactionUseCase useCase;

    @Test
    void shouldPersistValidTransaction() {
        var input = new PersistTransactionInput("Compra no mercado", 12500L, Category.GROCERIES, TransactionType.EXPENSE);
        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var output = useCase.execute(input);

        assertThat(output.description()).isEqualTo("Compra no mercado");
        assertThat(output.category()).isEqualTo("GROCERIES");
        assertThat(output.type()).isEqualTo("EXPENSE");
        assertThat(output.value()).isEqualTo(12500.0);
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void shouldRejectAmountLessThanOrEqualToZero() {
        var input = new PersistTransactionInput("Café", 0L, Category.OTHER, TransactionType.EXPENSE);

        assertThatThrownBy(() -> useCase.execute(input))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("maior que zero");

        verify(transactionRepository, never()).save(any());
    }

    @Test
    void shouldRejectBlankDescription() {
        var input = new PersistTransactionInput("   ", 5000L, Category.AUTO, TransactionType.EXPENSE);

        assertThatThrownBy(() -> useCase.execute(input))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("descrição");

        verify(transactionRepository, never()).save(any());
    }

    @Test
    void shouldRejectMissingType() {
        var input = new PersistTransactionInput("Farmácia", 4200L, Category.PHARMA, null);

        assertThatThrownBy(() -> useCase.execute(input))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("tipo");

        verify(transactionRepository, never()).save(any());
    }

    @Test
    void shouldReturnFriendlyMessageOnToolValidationError() {
        var input = new PersistTransactionInput("", -100L, Category.GROCERIES, TransactionType.EXPENSE);

        String toolResponse = useCase.persistTransactionTool(input);

        assertThat(toolResponse).startsWith("Erro de validação ao salvar transação:");
        verify(transactionRepository, never()).save(any());
    }
}
