package dio.budgeting.application;

import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import dio.budgeting.domain.TransactionType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetFinancialSummaryUseCaseTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private GetFinancialSummaryUseCase useCase;

    @Test
    void shouldCalculateIncomeExpenseAndBalance() {
        var salary = new Transaction("Salário mensal", 500000L, Category.SALARY, TransactionType.INCOME);
        var groceries = new Transaction("Supermercado", 15000L, Category.GROCERIES, TransactionType.EXPENSE);
        var pharma = new Transaction("Farmácia", 5000L, Category.PHARMA, TransactionType.EXPENSE);

        when(transactionRepository.findAll()).thenReturn(List.of(salary, groceries, pharma));

        var summary = useCase.execute(null, null);

        assertThat(summary.totalIncomeInCents()).isEqualTo(500000L);
        assertThat(summary.totalExpenseInCents()).isEqualTo(20000L);
        assertThat(summary.balanceInCents()).isEqualTo(480000L);
        assertThat(summary.totalIncomeInReais()).isEqualTo(5000.00);
        assertThat(summary.totalExpenseInReais()).isEqualTo(200.00);
        assertThat(summary.balanceInReais()).isEqualTo(4800.00);
        assertThat(summary.transactionCount()).isEqualTo(3);
    }

    @Test
    void shouldFilterSummaryByCategory() {
        var groceries = new Transaction("Supermercado", 15000L, Category.GROCERIES, TransactionType.EXPENSE);
        when(transactionRepository.findAllByCategory(Category.GROCERIES)).thenReturn(List.of(groceries));

        var summary = useCase.execute(Category.GROCERIES, null);

        assertThat(summary.totalExpenseInReais()).isEqualTo(150.00);
        assertThat(summary.transactionCount()).isEqualTo(1);
        assertThat(summary.categoryFilter()).isEqualTo("GROCERIES");
    }
}
