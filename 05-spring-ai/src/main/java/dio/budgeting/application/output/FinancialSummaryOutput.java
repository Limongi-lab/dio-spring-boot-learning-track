package dio.budgeting.application.output;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record FinancialSummaryOutput(
        long totalIncomeInCents,
        long totalExpenseInCents,
        long balanceInCents,
        double totalIncomeInReais,
        double totalExpenseInReais,
        double balanceInReais,
        int transactionCount,
        String categoryFilter,
        String typeFilter
) {
    public static FinancialSummaryOutput of(
            long totalIncomeInCents,
            long totalExpenseInCents,
            int transactionCount,
            String categoryFilter,
            String typeFilter) {
        long balanceInCents = totalIncomeInCents - totalExpenseInCents;
        return new FinancialSummaryOutput(
                totalIncomeInCents,
                totalExpenseInCents,
                balanceInCents,
                toReais(totalIncomeInCents),
                toReais(totalExpenseInCents),
                toReais(balanceInCents),
                transactionCount,
                categoryFilter,
                typeFilter
        );
    }

    private static double toReais(long amountInCents) {
        return BigDecimal.valueOf(amountInCents)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
