package fi.rkrs.costflow.dto.response;

import fi.rkrs.costflow.model.Income;
import fi.rkrs.costflow.model.IncomeSource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class IncomeResponseTests {

    @Test
    void fromCopiesAllEntityFields() {
        UUID id = UUID.randomUUID();
        Income income = Income.builder()
                .id(id)
                .description("Monthly salary")
                .amount(new BigDecimal("3200.00"))
                .source(IncomeSource.SALARY)
                .date(LocalDate.of(2026, 11, 1))
                .build();

        IncomeResponse response = IncomeResponse.from(income);

        assertThat(response.id()).isEqualTo(id);
        assertThat(response.description()).isEqualTo("Monthly salary");
        assertThat(response.amount()).isEqualByComparingTo(new BigDecimal("3200.00"));
        assertThat(response.source()).isEqualTo(IncomeSource.SALARY);
        assertThat(response.date()).isEqualTo(LocalDate.of(2026, 11, 1));
    }
}
