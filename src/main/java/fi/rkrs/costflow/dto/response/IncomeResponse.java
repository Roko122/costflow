package fi.rkrs.costflow.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import fi.rkrs.costflow.model.Income;
import fi.rkrs.costflow.model.IncomeSource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record IncomeResponse(
        UUID id,
        String description,
        BigDecimal amount,
        IncomeSource source,
        LocalDate date) {

    public static IncomeResponse from(Income income) {
        return new IncomeResponse(
                income.getId(),
                income.getDescription(),
                income.getAmount(),
                income.getSource(),
                income.getDate());
    }
}
