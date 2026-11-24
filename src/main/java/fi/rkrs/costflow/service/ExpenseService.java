package fi.rkrs.costflow.service;

import fi.rkrs.costflow.dto.request.CreateExpenseRequest;
import fi.rkrs.costflow.dto.response.ExpenseResponse;
import fi.rkrs.costflow.exception.ExpenseNotFoundException;
import fi.rkrs.costflow.model.Expense;
import fi.rkrs.costflow.model.ExpenseCategory;
import fi.rkrs.costflow.repository.ExpenseRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;

    public ExpenseService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    @Transactional
    public ExpenseResponse create(CreateExpenseRequest request) {
        log.debug("Creating expense category={} amount={} date={}",
                request.category(), request.amount(), request.date());
        Expense saved = expenseRepository.save(request.toEntity());
        log.info("Created expense id={} category={} amount={} date={}",
                saved.getId(), saved.getCategory(), saved.getAmount(), saved.getDate());
        return ExpenseResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> getAll() {
        log.debug("Fetching all expenses");
        List<ExpenseResponse> expenses = expenseRepository.findAll().stream()
                .map(ExpenseResponse::from)
                .toList();
        log.debug("Fetched {} expenses", expenses.size());
        return expenses;
    }

    @Transactional(readOnly = true)
    public ExpenseResponse getById(UUID id) {
        log.debug("Fetching expense id={}", id);
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ExpenseNotFoundException(id));
        return ExpenseResponse.from(expense);
    }

    @Transactional
    public ExpenseResponse update(UUID id, CreateExpenseRequest request) {
        log.debug("Updating expense id={} category={} amount={} date={}",
                id, request.category(), request.amount(), request.date());
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ExpenseNotFoundException(id));
        expense.setDescription(request.description());
        expense.setAmount(request.amount());
        expense.setCategory(request.category());
        expense.setDate(request.date());
        ExpenseResponse updated = ExpenseResponse.from(expenseRepository.save(expense));
        log.info("Updated expense id={} category={} amount={} date={}",
                updated.id(), updated.category(), updated.amount(), updated.date());
        return updated;
    }

    @Transactional
    public void delete(UUID id) {
        log.debug("Deleting expense id={}", id);
        if (!expenseRepository.existsById(id)) {
            throw new ExpenseNotFoundException(id);
        }
        expenseRepository.deleteById(id);
        log.info("Deleted expense id={}", id);
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> getByCategory(ExpenseCategory category) {
        log.debug("Fetching expenses by category={}", category);
        List<ExpenseResponse> expenses = expenseRepository.findByCategory(category).stream()
                .map(ExpenseResponse::from)
                .toList();
        log.debug("Fetched {} expenses for category={}", expenses.size(), category);
        return expenses;
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> getByDateBetween(LocalDate startDate, LocalDate endDate) {
        log.debug("Fetching expenses between startDate={} and endDate={}", startDate, endDate);
        validateDateRange(startDate, endDate);
        List<ExpenseResponse> expenses = expenseRepository.findByDateBetween(startDate, endDate).stream()
                .map(ExpenseResponse::from)
                .toList();
        log.debug("Fetched {} expenses for the requested date range", expenses.size());
        return expenses;
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> getByCategoryAndDateBetween(
            ExpenseCategory category, LocalDate startDate, LocalDate endDate) {
        log.debug("Fetching expenses by category={} between startDate={} and endDate={}",
                category, startDate, endDate);
        validateDateRange(startDate, endDate);
        List<ExpenseResponse> expenses = expenseRepository
                .findByCategoryAndDateBetween(category, startDate, endDate).stream()
                .map(ExpenseResponse::from)
                .toList();
        log.debug("Fetched {} expenses for category={} in the requested date range",
                expenses.size(), category);
        return expenses;
    }

    private void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            log.warn("Rejected invalid expense date range: startDate={} is after endDate={}",
                    startDate, endDate);
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
    }
}
