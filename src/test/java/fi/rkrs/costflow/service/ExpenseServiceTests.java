package fi.rkrs.costflow.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import fi.rkrs.costflow.dto.request.CreateExpenseRequest;
import fi.rkrs.costflow.dto.response.ExpenseResponse;
import fi.rkrs.costflow.exception.ExpenseNotFoundException;
import fi.rkrs.costflow.model.Expense;
import fi.rkrs.costflow.model.ExpenseCategory;
import fi.rkrs.costflow.repository.ExpenseRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ExpenseServiceTests {

    private static final LocalDate DATE = LocalDate.of(2026, 11, 2);
    private static final BigDecimal AMOUNT = new BigDecimal("9.50");
    private static final ExpenseCategory CATEGORY = ExpenseCategory.RESTAURANTS;
    private static final String DESCRIPTION = "Lunch";

    @Mock
    private ExpenseRepository expenseRepository;

    @InjectMocks
    private ExpenseService expenseService;

    private Expense expense(UUID id, String description, String amount, ExpenseCategory category, LocalDate date) {
        return new Expense(id, description, new BigDecimal(amount), category, date);
    }

    private CreateExpenseRequest createRequest() {
        return new CreateExpenseRequest(DESCRIPTION, AMOUNT, CATEGORY, DATE);
    }

    @Test
    void createSavesExpenseAndReturnsMappedResponse() {
        UUID id = UUID.randomUUID();
        when(expenseRepository.save(any(Expense.class)))
                .thenReturn(expense(id, DESCRIPTION, "9.50", CATEGORY, DATE));

        ExpenseResponse response = expenseService.create(createRequest());

        assertThat(response.id()).isEqualTo(id);
        assertThat(response.description()).isEqualTo(DESCRIPTION);
        assertThat(response.amount()).isEqualByComparingTo(AMOUNT);
        assertThat(response.category()).isEqualTo(CATEGORY);
        assertThat(response.date()).isEqualTo(DATE);
        verify(expenseRepository).save(any(Expense.class));
    }

    @Test
    void getAllReturnsAllExpensesAsResponses() {
        Expense first = expense(UUID.randomUUID(), "Groceries", "45.90", ExpenseCategory.GROCERIES, DATE);
        Expense second = expense(UUID.randomUUID(), "Bus ticket", "2.80", ExpenseCategory.PUBLIC_TRANSPORT, DATE);
        when(expenseRepository.findAll()).thenReturn(List.of(first, second));

        List<ExpenseResponse> result = expenseService.getAll();

        assertThat(result).hasSize(2);
        assertThat(result.getFirst().description()).isEqualTo("Groceries");
        assertThat(result.getLast().description()).isEqualTo("Bus ticket");
    }

    @Test
    void getByIdReturnsMappedResponseWhenExpenseExists() {
        UUID id = UUID.randomUUID();
        when(expenseRepository.findById(id))
                .thenReturn(Optional.of(expense(id, DESCRIPTION, "9.50", CATEGORY, DATE)));

        ExpenseResponse response = expenseService.getById(id);

        assertThat(response.id()).isEqualTo(id);
        assertThat(response.description()).isEqualTo(DESCRIPTION);
    }

    @Test
    void getByIdThrowsExpenseNotFoundExceptionWhenExpenseDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(expenseRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> expenseService.getById(id))
                .isInstanceOf(ExpenseNotFoundException.class)
                .hasMessageContaining(id.toString());
    }

    @Test
    void updateChangesAllFieldsAndReturnsMappedResponse() {
        UUID id = UUID.randomUUID();
        Expense existing = expense(id, "Old", "1.00", ExpenseCategory.OTHER, DATE.minusDays(1));
        when(expenseRepository.findById(id)).thenReturn(Optional.of(existing));
        when(expenseRepository.save(existing))
                .thenReturn(expense(id, DESCRIPTION, "9.50", CATEGORY, DATE));

        ExpenseResponse response = expenseService.update(id, createRequest());

        assertThat(response.id()).isEqualTo(id);
        assertThat(existing.getDescription()).isEqualTo(DESCRIPTION);
        assertThat(existing.getAmount()).isEqualByComparingTo(AMOUNT);
        assertThat(existing.getCategory()).isEqualTo(CATEGORY);
        assertThat(existing.getDate()).isEqualTo(DATE);
        verify(expenseRepository).save(existing);
    }

    @Test
    void updateThrowsExpenseNotFoundExceptionWhenExpenseDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(expenseRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> expenseService.update(id, createRequest()))
                .isInstanceOf(ExpenseNotFoundException.class)
                .hasMessageContaining(id.toString());
        verify(expenseRepository, never()).save(any(Expense.class));
    }

    @Test
    void deleteRemovesExpenseWhenExpenseExists() {
        UUID id = UUID.randomUUID();
        when(expenseRepository.existsById(id)).thenReturn(true);

        expenseService.delete(id);

        verify(expenseRepository).deleteById(id);
    }

    @Test
    void deleteThrowsExpenseNotFoundExceptionWhenExpenseDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(expenseRepository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> expenseService.delete(id))
                .isInstanceOf(ExpenseNotFoundException.class)
                .hasMessageContaining(id.toString());
        verify(expenseRepository, never()).deleteById(id);
    }

    @Test
    void getByCategoryReturnsOnlyExpensesInThatCategory() {
        Expense groceries = expense(UUID.randomUUID(), "Groceries", "45.90", ExpenseCategory.GROCERIES, DATE);
        when(expenseRepository.findByCategory(ExpenseCategory.GROCERIES)).thenReturn(List.of(groceries));

        List<ExpenseResponse> result = expenseService.getByCategory(ExpenseCategory.GROCERIES);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().category()).isEqualTo(ExpenseCategory.GROCERIES);
    }

    @Test
    void getByCategoryReturnsEmptyListWhenNoExpensesInCategory() {
        when(expenseRepository.findByCategory(ExpenseCategory.GROCERIES)).thenReturn(List.of());

        List<ExpenseResponse> result = expenseService.getByCategory(ExpenseCategory.GROCERIES);

        assertThat(result).isEmpty();
    }

    @Test
    void getByDateBetweenReturnsExpensesWithinRange() {
        Expense first = expense(UUID.randomUUID(), "Groceries", "45.90", ExpenseCategory.GROCERIES, LocalDate.of(2026, 11, 1));
        Expense second = expense(UUID.randomUUID(), "Bus ticket", "2.80", ExpenseCategory.PUBLIC_TRANSPORT, LocalDate.of(2026, 11, 15));
        when(expenseRepository.findByDateBetween(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)))
                .thenReturn(List.of(first, second));

        List<ExpenseResponse> result = expenseService.getByDateBetween(
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30));

        assertThat(result).hasSize(2);
    }

    @Test
    void getByDateBetweenThrowsIllegalArgumentExceptionWhenStartIsAfterEnd() {
        assertThatThrownBy(() -> expenseService.getByDateBetween(
                LocalDate.of(2026, 11, 30), LocalDate.of(2026, 11, 1)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Start date cannot be after end date");
        verifyNoInteractions(expenseRepository);
    }
}
