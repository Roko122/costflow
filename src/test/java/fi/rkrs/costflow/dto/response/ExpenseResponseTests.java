package fi.rkrs.costflow.dto.response;

import fi.rkrs.costflow.model.Expense;
import fi.rkrs.costflow.model.ExpenseCategory;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExpenseResponseTests {

    @Test
    void fromCopiesAllEntityFields() {
        UUID id = UUID.randomUUID();
        Expense expense = Expense.builder()
                .id(id)
                .description("Lunch")
                .amount(new BigDecimal("9.50"))
                .category(ExpenseCategory.RESTAURANTS)
                .date(LocalDate.of(2026, 11, 2))
                .build();

        ExpenseResponse response = ExpenseResponse.from(expense);

        assertThat(response.id()).isEqualTo(id);
        assertThat(response.description()).isEqualTo("Lunch");
        assertThat(response.amount()).isEqualByComparingTo(new BigDecimal("9.50"));
        assertThat(response.category()).isEqualTo(ExpenseCategory.RESTAURANTS);
        assertThat(response.date()).isEqualTo(LocalDate.of(2026, 11, 2));
    }
}
