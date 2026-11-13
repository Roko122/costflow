package fi.rkrs.costflow.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import fi.rkrs.costflow.model.Expense;
import fi.rkrs.costflow.model.ExpenseCategory;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ExpenseResponse(
        UUID id,
        String description,
        BigDecimal amount,
        ExpenseCategory category,
        LocalDate date) {

    public static ExpenseResponse from(Expense expense) {
        return new ExpenseResponse(
                expense.getId(),
                expense.getDescription(),
                expense.getAmount(),
                expense.getCategory(),
                expense.getDate());
    }
}
