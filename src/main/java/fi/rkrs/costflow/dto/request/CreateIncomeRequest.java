package fi.rkrs.costflow.dto.request;

import fi.rkrs.costflow.model.Income;
import fi.rkrs.costflow.model.IncomeSource;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateIncomeRequest(
        @NotBlank @Size(max = 255, message = "must be at most 255 characters") String description,
        @NotNull @Positive
        @Digits(integer = 17, fraction = 2, message = "must have at most 2 decimal places")
        BigDecimal amount,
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
