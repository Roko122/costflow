package fi.rkrs.costflow.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import fi.rkrs.costflow.dto.response.SummaryResponse;
import fi.rkrs.costflow.model.Expense;
import fi.rkrs.costflow.model.ExpenseCategory;
import fi.rkrs.costflow.model.Income;
import fi.rkrs.costflow.model.IncomeSource;
import fi.rkrs.costflow.repository.ExpenseRepository;
import fi.rkrs.costflow.repository.IncomeRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SummaryServiceTests {

    private static final LocalDate DATE = LocalDate.of(2026, 11, 2);

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private IncomeRepository incomeRepository;

    @InjectMocks
    private SummaryService summaryService;

    private Expense expense(String amount, ExpenseCategory category, LocalDate date) {
        return new Expense(UUID.randomUUID(), "Expense", new BigDecimal(amount), category, date);
    }

    private Income income(String amount, LocalDate date) {
        return income(amount, IncomeSource.SALARY, date);
    }

    private Income income(String amount, IncomeSource source, LocalDate date) {
        return new Income(UUID.randomUUID(), "Income", new BigDecimal(amount), source, date);
    }

    @Test
    void getSummaryReturnsCorrectTotalsAndBalance() {
        when(incomeRepository.findAll()).thenReturn(
                List.of(
                        income("2500.00", IncomeSource.SALARY, DATE),
                        income("800.00", IncomeSource.BUSINESS, DATE)));
        when(expenseRepository.findAll()).thenReturn(
                List.of(
                        expense("45.90", ExpenseCategory.GROCERIES, DATE),
                        expense("9.50", ExpenseCategory.RESTAURANTS, DATE),
                        expense("3.20", ExpenseCategory.RESTAURANTS, DATE)));

        SummaryResponse summary = summaryService.getSummary();

        assertThat(summary.totalIncome()).isEqualByComparingTo("3300.00");
        assertThat(summary.totalExpenses()).isEqualByComparingTo("58.60");
        assertThat(summary.balance()).isEqualByComparingTo("3241.40");
        assertThat(summary.categoryTotals()).hasSize(2);
        assertThat(summary.categoryTotals().get(ExpenseCategory.GROCERIES)).isEqualByComparingTo("45.90");
        assertThat(summary.categoryTotals().get(ExpenseCategory.RESTAURANTS)).isEqualByComparingTo("12.70");
        assertThat(summary.sourceTotals()).hasSize(2);
        assertThat(summary.sourceTotals().get(IncomeSource.SALARY)).isEqualByComparingTo("2500.00");
        assertThat(summary.sourceTotals().get(IncomeSource.BUSINESS)).isEqualByComparingTo("800.00");
    }

    @Test
    void getSummaryWithEmptyDatabaseReturnsZeros() {
        when(incomeRepository.findAll()).thenReturn(List.of());
        when(expenseRepository.findAll()).thenReturn(List.of());

        SummaryResponse summary = summaryService.getSummary();

        assertThat(summary.totalIncome()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(summary.totalExpenses()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(summary.balance()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(summary.categoryTotals()).isEmpty();
        assertThat(summary.sourceTotals()).isEmpty();
    }

    @Test
    void getSummaryWithOnlyIncomesReturnsPositiveBalance() {
        when(incomeRepository.findAll()).thenReturn(List.of(income("1200.50", DATE)));
        when(expenseRepository.findAll()).thenReturn(List.of());

        SummaryResponse summary = summaryService.getSummary();

        assertThat(summary.totalIncome()).isEqualByComparingTo("1200.50");
        assertThat(summary.totalExpenses()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(summary.balance()).isEqualByComparingTo("1200.50");
        assertThat(summary.categoryTotals()).isEmpty();
        assertThat(summary.sourceTotals()).hasSize(1);
        assertThat(summary.sourceTotals().get(IncomeSource.SALARY)).isEqualByComparingTo("1200.50");
    }

    @Test
    void getSummaryWithOnlyExpensesReturnsNegativeBalance() {
        when(incomeRepository.findAll()).thenReturn(List.of());
        when(expenseRepository.findAll()).thenReturn(List.of(expense("75.00", ExpenseCategory.OTHER, DATE)));

        SummaryResponse summary = summaryService.getSummary();

        assertThat(summary.totalIncome()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(summary.totalExpenses()).isEqualByComparingTo("75.00");
        assertThat(summary.balance()).isEqualByComparingTo("-75.00");
        assertThat(summary.sourceTotals()).isEmpty();
    }

    @Test
    void getSummaryByDateRangeReturnsFilteredSummary() {
        LocalDate start = LocalDate.of(2026, 11, 1);
        LocalDate end = LocalDate.of(2026, 11, 30);
        when(incomeRepository.findByDateBetween(start, end)).thenReturn(List.of(income("2500.00", DATE)));
        when(expenseRepository.findByDateBetween(start, end))
                .thenReturn(List.of(expense("45.90", ExpenseCategory.GROCERIES, DATE)));

        SummaryResponse summary = summaryService.getSummary(start, end);

        assertThat(summary.totalIncome()).isEqualByComparingTo("2500.00");
        assertThat(summary.totalExpenses()).isEqualByComparingTo("45.90");
        assertThat(summary.balance()).isEqualByComparingTo("2454.10");
        assertThat(summary.categoryTotals().get(ExpenseCategory.GROCERIES)).isEqualByComparingTo("45.90");
        assertThat(summary.sourceTotals().get(IncomeSource.SALARY)).isEqualByComparingTo("2500.00");
        verify(incomeRepository).findByDateBetween(start, end);
        verify(expenseRepository).findByDateBetween(start, end);
    }

    @Test
    void getSummaryByDateRangeReturnsZerosWhenNothingWithinRange() {
        LocalDate start = LocalDate.of(2026, 10, 1);
        LocalDate end = LocalDate.of(2026, 10, 31);
        when(incomeRepository.findByDateBetween(start, end)).thenReturn(List.of());
        when(expenseRepository.findByDateBetween(start, end)).thenReturn(List.of());

        SummaryResponse summary = summaryService.getSummary(start, end);

        assertThat(summary.totalIncome()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(summary.totalExpenses()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(summary.balance()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(summary.categoryTotals()).isEmpty();
        assertThat(summary.sourceTotals()).isEmpty();
    }

    @Test
    void getSummaryByDateRangeThrowsIllegalArgumentExceptionWhenStartIsAfterEnd() {
        assertThatThrownBy(() -> summaryService.getSummary(
                LocalDate.of(2026, 11, 30), LocalDate.of(2026, 11, 1)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Start date cannot be after end date");
        verifyNoInteractions(incomeRepository, expenseRepository);
    }
}
