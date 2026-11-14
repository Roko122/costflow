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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;

    public ExpenseService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    @Transactional
    public ExpenseResponse create(CreateExpenseRequest request) {
        Expense saved = expenseRepository.save(request.toEntity());
        return ExpenseResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> getAll() {
        return expenseRepository.findAll().stream()
                .map(ExpenseResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ExpenseResponse getById(UUID id) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ExpenseNotFoundException(id));
        return ExpenseResponse.from(expense);
    }

    @Transactional
    public ExpenseResponse update(UUID id, CreateExpenseRequest request) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ExpenseNotFoundException(id));
        expense.setDescription(request.description());
        expense.setAmount(request.amount());
        expense.setCategory(request.category());
        expense.setDate(request.date());
        return ExpenseResponse.from(expenseRepository.save(expense));
    }

    @Transactional
    public void delete(UUID id) {
        if (!expenseRepository.existsById(id)) {
            throw new ExpenseNotFoundException(id);
        }
        expenseRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> getByCategory(ExpenseCategory category) {
        return expenseRepository.findByCategory(category).stream()
                .map(ExpenseResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> getByDateBetween(LocalDate startDate, LocalDate endDate) {
        validateDateRange(startDate, endDate);
        return expenseRepository.findByDateBetween(startDate, endDate).stream()
                .map(ExpenseResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> getByCategoryAndDateBetween(
            ExpenseCategory category, LocalDate startDate, LocalDate endDate) {
        validateDateRange(startDate, endDate);
        return expenseRepository.findByCategoryAndDateBetween(category, startDate, endDate).stream()
                .map(ExpenseResponse::from)
                .toList();
    }

    private void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
    }
}
