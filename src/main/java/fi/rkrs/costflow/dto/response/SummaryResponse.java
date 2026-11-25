package fi.rkrs.costflow.dto.response;

import fi.rkrs.costflow.model.ExpenseCategory;
import fi.rkrs.costflow.model.IncomeSource;
import java.math.BigDecimal;
import java.util.Map;

public record SummaryResponse(
        BigDecimal totalIncome,
        BigDecimal totalExpenses,
        BigDecimal balance,
        BigDecimal averageDailyExpense,
        ExpenseResponse biggestExpense,
        int expenseCount,
        Map<ExpenseCategory, BigDecimal> categoryTotals,
        Map<IncomeSource, BigDecimal> sourceTotals) {
}
