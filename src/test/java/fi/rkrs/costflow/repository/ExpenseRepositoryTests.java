package fi.rkrs.costflow.repository;

import fi.rkrs.costflow.model.Expense;
import fi.rkrs.costflow.model.ExpenseCategory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ExpenseRepositoryTests {

    @Autowired
    private ExpenseRepository expenseRepository;

    private Expense createExpense(String description, String amount, ExpenseCategory category, LocalDate date) {
        return new Expense(null, description, new BigDecimal(amount), category, date);
    }

    @Test
    void findByCategoryReturnsOnlyExpensesInThatCategory() {
        expenseRepository.save(createExpense("Groceries", "45.90", ExpenseCategory.GROCERIES, LocalDate.of(2026, 11, 1)));
        expenseRepository.save(createExpense("Bus ticket", "2.80", ExpenseCategory.PUBLIC_TRANSPORT, LocalDate.of(2026, 11, 2)));
        expenseRepository.save(createExpense("Dinner out", "32.50", ExpenseCategory.RESTAURANTS, LocalDate.of(2026, 11, 3)));

        List<Expense> result = expenseRepository.findByCategory(ExpenseCategory.GROCERIES);

        assertThat(result).hasSize(1);
        assertThat(result).allMatch(expense -> expense.getCategory() == ExpenseCategory.GROCERIES);
    }

    @Test
    void findByCategoryReturnsEmptyListWhenCategoryNotFound() {
        expenseRepository.save(createExpense("Rent", "850.00", ExpenseCategory.HOUSING, LocalDate.of(2026, 11, 1)));

        List<Expense> result = expenseRepository.findByCategory(ExpenseCategory.OTHER);

        assertThat(result).isEmpty();
    }

    @Test
    void findByDateBetweenReturnsOnlyExpensesWithinRange() {
        expenseRepository.save(createExpense("Groceries", "45.90", ExpenseCategory.GROCERIES, LocalDate.of(2026, 11, 1)));
        expenseRepository.save(createExpense("Bus ticket", "2.80", ExpenseCategory.PUBLIC_TRANSPORT, LocalDate.of(2026, 11, 15)));
        expenseRepository.save(createExpense("Dinner out", "32.50", ExpenseCategory.RESTAURANTS, LocalDate.of(2026, 11, 30)));

        List<Expense> result = expenseRepository.findByDateBetween(
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 15));

        assertThat(result).hasSize(2);
        assertThat(result).allMatch(expense -> !expense.getDate().isBefore(LocalDate.of(2026, 11, 1)));
        assertThat(result).allMatch(expense -> !expense.getDate().isAfter(LocalDate.of(2026, 11, 15)));
    }

    @Test
    void findByDateBetweenIsInclusiveOnBothBoundaries() {
        expenseRepository.save(createExpense("Groceries", "45.90", ExpenseCategory.GROCERIES, LocalDate.of(2026, 11, 1)));
        expenseRepository.save(createExpense("Dinner out", "32.50", ExpenseCategory.RESTAURANTS, LocalDate.of(2026, 11, 30)));

        List<Expense> result = expenseRepository.findByDateBetween(
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30));

        assertThat(result).hasSize(2);
    }

    @Test
    void findByCategoryAndDateBetweenReturnsExpensesMatchingBothCriteria() {
        expenseRepository.save(createExpense("Groceries", "45.90", ExpenseCategory.GROCERIES, LocalDate.of(2026, 11, 5)));
        expenseRepository.save(createExpense("Bus ticket", "2.80", ExpenseCategory.PUBLIC_TRANSPORT, LocalDate.of(2026, 11, 10)));
        expenseRepository.save(createExpense("Dinner out", "32.50", ExpenseCategory.RESTAURANTS, LocalDate.of(2026, 11, 20)));

        List<Expense> result = expenseRepository.findByCategoryAndDateBetween(
                ExpenseCategory.GROCERIES, LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 10));

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getDescription()).isEqualTo("Groceries");
    }

    @Test
    void savedExpenseHasGeneratedUuidId() {
        Expense saved = expenseRepository.save(createExpense("Groceries", "45.90", ExpenseCategory.GROCERIES, LocalDate.of(2026, 11, 5)));

        assertThat(saved.getId()).isNotNull();
        assertThat(expenseRepository.findById(saved.getId())).isPresent();
    }
}
