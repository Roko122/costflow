package fi.rkrs.costflow.dto.request;

import fi.rkrs.costflow.model.Expense;
import fi.rkrs.costflow.model.ExpenseCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateExpenseRequest(
        @NotBlank String description,
        @NotNull @Positive BigDecimal amount,
        @NotNull ExpenseCategory category,
        @NotNull @PastOrPresent LocalDate date) {

    public Expense toEntity() {
        return Expense.builder()
                .description(description)
                .amount(amount)
                .category(category)
                .date(date)
                .build();
    }
}
