package fi.rkrs.costflow.dto.request;

import fi.rkrs.costflow.model.Income;
import fi.rkrs.costflow.model.IncomeSource;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CreateIncomeRequestTests {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            validator = factory.getValidator();
        }
    }

    private CreateIncomeRequest createRequest(String description, String amount,
                                              IncomeSource source, LocalDate date) {
        return new CreateIncomeRequest(description, new BigDecimal(amount), source, date);
    }

    @Test
    void validRequestHasNoViolations() {
        CreateIncomeRequest request = createRequest(
                "Monthly salary", "3200.00", IncomeSource.SALARY, LocalDate.now().minusDays(1));

        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void blankDescriptionIsRejected() {
        Set<ConstraintViolation<CreateIncomeRequest>> violations =
                validator.validate(createRequest(null, "3200.00", IncomeSource.SALARY, LocalDate.now()));

        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getPropertyPath().toString()).isEqualTo("description");
    }

    @Test
    void nullSourceIsRejected() {
        Set<ConstraintViolation<CreateIncomeRequest>> violations =
                validator.validate(createRequest("Monthly salary", "3200.00", null, LocalDate.now()));

        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getPropertyPath().toString()).isEqualTo("source");
    }

    @Test
    void negativeAmountIsRejected() {
        Set<ConstraintViolation<CreateIncomeRequest>> violations =
                validator.validate(createRequest(
                        "Monthly salary", "-5.00", IncomeSource.SALARY, LocalDate.now()));

        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getPropertyPath().toString()).isEqualTo("amount");
    }

    @Test
    void amountWithMoreThanTwoDecimalsIsRejected() {
        Set<ConstraintViolation<CreateIncomeRequest>> violations =
                validator.validate(createRequest(
                        "Monthly salary", "1.214335", IncomeSource.SALARY, LocalDate.now()));

        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getPropertyPath().toString()).isEqualTo("amount");
        assertThat(violations.iterator().next().getMessage())
                .isEqualTo("must have at most 2 decimal places");
    }

    @Test
    void amountWithTwoDecimalsIsAccepted() {
        CreateIncomeRequest request = createRequest(
                "Monthly salary", "1.21", IncomeSource.SALARY, LocalDate.now());

        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void descriptionLongerThan255CharactersIsRejected() {
        Set<ConstraintViolation<CreateIncomeRequest>> violations =
                validator.validate(createRequest(
                        "a".repeat(256), "3200.00", IncomeSource.SALARY, LocalDate.now()));

        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getPropertyPath().toString()).isEqualTo("description");
        assertThat(violations.iterator().next().getMessage())
                .isEqualTo("must be at most 255 characters");
    }

    @Test
    void descriptionWith255CharactersIsAccepted() {
        CreateIncomeRequest request = createRequest(
                "a".repeat(255), "3200.00", IncomeSource.SALARY, LocalDate.now());

        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void futureDateIsRejected() {
        Set<ConstraintViolation<CreateIncomeRequest>> violations =
                validator.validate(createRequest(
                        "Monthly salary", "3200.00", IncomeSource.SALARY, LocalDate.now().plusDays(2)));

        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getPropertyPath().toString()).isEqualTo("date");
    }

    @Test
    void toEntityCopiesAllFields() {
        CreateIncomeRequest request = createRequest(
                "Monthly salary", "3200.00", IncomeSource.SALARY, LocalDate.of(2026, 11, 1));

        Income entity = request.toEntity();

        assertThat(entity.getId()).isNull();
        assertThat(entity.getDescription()).isEqualTo("Monthly salary");
        assertThat(entity.getAmount()).isEqualByComparingTo(new BigDecimal("3200.00"));
        assertThat(entity.getSource()).isEqualTo(IncomeSource.SALARY);
        assertThat(entity.getDate()).isEqualTo(LocalDate.of(2026, 11, 1));
    }
}
