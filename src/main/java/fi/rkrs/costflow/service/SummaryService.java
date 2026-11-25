package fi.rkrs.costflow.service;

import fi.rkrs.costflow.dto.response.ExpenseResponse;
import fi.rkrs.costflow.dto.response.SummaryResponse;
import fi.rkrs.costflow.model.Expense;
import fi.rkrs.costflow.model.ExpenseCategory;
import fi.rkrs.costflow.model.Income;
import fi.rkrs.costflow.model.IncomeSource;
import fi.rkrs.costflow.repository.ExpenseRepository;
import fi.rkrs.costflow.repository.IncomeRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.LongSummaryStatistics;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class SummaryService {

    private final ExpenseRepository expenseRepository;
    private final IncomeRepository incomeRepository;

    public SummaryService(ExpenseRepository expenseRepository, IncomeRepository incomeRepository) {
        this.expenseRepository = expenseRepository;
        this.incomeRepository = incomeRepository;
    }

    @Transactional(readOnly = true)
    public SummaryResponse getSummary() {
        log.debug("Building summary for all time");
        return buildSummary(incomeRepository.findAll(), expenseRepository.findAll(), null, null);
    }

    @Transactional(readOnly = true)
    public SummaryResponse getSummary(LocalDate startDate, LocalDate endDate) {
        log.debug("Building summary between startDate={} and endDate={}", startDate, endDate);
        validateDateRange(startDate, endDate);
        return buildSummary(
                incomeRepository.findByDateBetween(startDate, endDate),
                expenseRepository.findByDateBetween(startDate, endDate),
                startDate,
                endDate);
    }

    private SummaryResponse buildSummary(
            List<Income> incomes, List<Expense> expenses, LocalDate startDate, LocalDate endDate) {
        BigDecimal totalIncome = sumOf(incomes.stream().map(Income::getAmount).toList());
        BigDecimal totalExpenses = sumOf(expenses.stream().map(Expense::getAmount).toList());
        Map<IncomeSource, BigDecimal> sourceTotals = incomes.stream()
        .collect(Collectors.groupingBy(
                Income::getSource,
                Collectors.reducing(BigDecimal.ZERO, Income::getAmount, BigDecimal::add)));
        Map<ExpenseCategory, BigDecimal> categoryTotals = expenses.stream()
                .collect(Collectors.groupingBy(
                        Expense::getCategory,
                        Collectors.reducing(BigDecimal.ZERO, Expense::getAmount, BigDecimal::add)));
        long periodDays = resolvePeriodDays(incomes, expenses, startDate, endDate);
        BigDecimal averageDailyExpense = averagePerDay(totalExpenses, periodDays);
        SummaryResponse summary = new SummaryResponse(
                totalIncome,
                totalExpenses,
                totalIncome.subtract(totalExpenses),
                averageDailyExpense,
                findBiggestExpense(expenses),
                expenses.size(),
                categoryTotals,
                sourceTotals);
        log.debug("Built summary from {} incomes and {} expenses over {} days: "
                        + "totalIncome={} totalExpenses={} balance={} averageDailyExpense={}",
                incomes.size(), expenses.size(), periodDays, summary.totalIncome(),
                summary.totalExpenses(), summary.balance(), summary.averageDailyExpense());

        SummaryResponse summary = new SummaryResponse(
                totalIncome, totalExpenses, totalIncome.subtract(totalExpenses), categoryTotals, sourceTotals);

        return summary;
    }

    /**
     * Resolves the length of the period the summary covers. An explicit date range is used as is;
     * otherwise the period spans from the earliest to the latest entry date (inclusive).
     */
    private long resolvePeriodDays(
            List<Income> incomes, List<Expense> expenses, LocalDate startDate, LocalDate endDate) {
        if (startDate != null && endDate != null) {
            return ChronoUnit.DAYS.between(startDate, endDate) + 1;
        }
        LongSummaryStatistics entryDays = Stream.concat(
                        incomes.stream().map(Income::getDate),
                        expenses.stream().map(Expense::getDate))
                .mapToLong(LocalDate::toEpochDay)
                .summaryStatistics();
        if (entryDays.getCount() == 0) {
            return 0;
        }
        return entryDays.getMax() - entryDays.getMin() + 1;
    }

    private BigDecimal averagePerDay(BigDecimal totalExpenses, long periodDays) {
        if (periodDays <= 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        return totalExpenses.divide(BigDecimal.valueOf(periodDays), 2, RoundingMode.HALF_UP);
    }

    private ExpenseResponse findBiggestExpense(List<Expense> expenses) {
        return expenses.stream()
                .max(Comparator.comparing(Expense::getAmount))
                .map(ExpenseResponse::from)
                .orElse(null);
    }

    private BigDecimal sumOf(List<BigDecimal> amounts) {
        return amounts.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            log.warn("Rejected invalid summary date range: startDate={} is after endDate={}",
                    startDate, endDate);
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
    }
}
