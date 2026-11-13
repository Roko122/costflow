package fi.rkrs.costflow.dto.request;

import fi.rkrs.costflow.model.Income;
import fi.rkrs.costflow.model.IncomeSource;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateIncomeRequest(
        @NotBlank String description,
        @NotNull @Positive BigDecimal amount,
        @NotNull IncomeSource source,
        @NotNull @PastOrPresent LocalDate date) {

    public Income toEntity() {
        return Income.builder()
                .description(description)
                .amount(amount)
                .source(source)
                .date(date)
                .build();
    }
}
