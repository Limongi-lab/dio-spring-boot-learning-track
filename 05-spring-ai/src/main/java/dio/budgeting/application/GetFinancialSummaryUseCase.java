package dio.budgeting.application;

import dio.budgeting.application.output.FinancialSummaryOutput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import dio.budgeting.domain.TransactionType;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GetFinancialSummaryUseCase {
    private final TransactionRepository transactionRepository;

    public GetFinancialSummaryUseCase(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Tool(
            name = "get-financial-summary",
            description = "Consulta o resumo financeiro com total de receitas, total de despesas, saldo atual e quantidade de transações, com filtro opcional por categoria ou tipo (INCOME/EXPENSE)"
    )
    public FinancialSummaryOutput execute(
            @ToolParam(description = "Categoria opcional para filtrar (GROCERIES, PHARMA, AUTO, SALARY, OTHER)", required = false) Category category,
            @ToolParam(description = "Tipo opcional para filtrar (INCOME para receitas ou EXPENSE para despesas)", required = false) TransactionType type) {

        List<Transaction> transactions = (category != null)
                ? transactionRepository.findAllByCategory(category)
                : transactionRepository.findAll();

        var filtered = transactions.stream()
                .filter(t -> type == null || t.getType() == type)
                .toList();

        long totalIncome = filtered.stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .mapToLong(Transaction::getAmount)
                .sum();

        long totalExpense = filtered.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .mapToLong(Transaction::getAmount)
                .sum();

        return FinancialSummaryOutput.of(
                totalIncome,
                totalExpense,
                filtered.size(),
                category != null ? category.name() : "ALL",
                type != null ? type.name() : "ALL"
        );
    }
}
