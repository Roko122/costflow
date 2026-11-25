package fi.rkrs.costflow.service;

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
import java.util.Map;
import java.util.stream.Collectors;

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
        return buildSummary(incomeRepository.findAll(), expenseRepository.findAll());
    }

    @Transactional(readOnly = true)
    public SummaryResponse getSummary(LocalDate startDate, LocalDate endDate) {
        log.debug("Building summary between startDate={} and endDate={}", startDate, endDate);
        validateDateRange(startDate, endDate);
        return buildSummary(
                incomeRepository.findByDateBetween(startDate, endDate),
                expenseRepository.findByDateBetween(startDate, endDate));
    }

    private SummaryResponse buildSummary(List<Income> incomes, List<Expense> expenses) {
        BigDecimal totalIncome = sumOf(incomes.stream().map(Income::getAmount).toList());
        BigDecimal totalExpenses = sumOf(expenses.stream().map(Expense::getAmount).toList());
        Map<ExpenseCategory, BigDecimal> categoryTotals = expenses.stream()
                .collect(Collectors.groupingBy(
                        Expense::getCategory,
                        Collectors.reducing(BigDecimal.ZERO, Expense::getAmount, BigDecimal::add)));
        Map<IncomeSource, BigDecimal> sourceTotals = incomes.stream()
                .collect(Collectors.groupingBy(
                        Income::getSource,
                        Collectors.reducing(BigDecimal.ZERO, Income::getAmount, BigDecimal::add)));
        SummaryResponse summary = new SummaryResponse(
                totalIncome, totalExpenses, totalIncome.subtract(totalExpenses), categoryTotals, sourceTotals);
        log.debug("Built summary from {} incomes and {} expenses: totalIncome={} totalExpenses={} balance={}",
                incomes.size(), expenses.size(), summary.totalIncome(), summary.totalExpenses(), summary.balance());
        return summary;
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
