package fi.rkrs.costflow.dto.request;

import fi.rkrs.costflow.model.Expense;
import fi.rkrs.costflow.model.ExpenseCategory;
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

class CreateExpenseRequestTests {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            validator = factory.getValidator();
        }
    }

    private CreateExpenseRequest createRequest(String description, String amount,
                                               ExpenseCategory category, LocalDate date) {
        return new CreateExpenseRequest(description, new BigDecimal(amount), category, date);
    }

    @Test
    void validRequestHasNoViolations() {
        CreateExpenseRequest request = createRequest(
                "Lunch", "9.50", ExpenseCategory.RESTAURANTS, LocalDate.now().minusDays(1));

        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void blankDescriptionIsRejected() {
        Set<ConstraintViolation<CreateExpenseRequest>> violations =
                validator.validate(createRequest(" ", "9.50", ExpenseCategory.RESTAURANTS, LocalDate.now()));

        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getPropertyPath().toString()).isEqualTo("description");
    }

    @Test
    void nullCategoryIsRejected() {
        Set<ConstraintViolation<CreateExpenseRequest>> violations =
                validator.validate(createRequest("Lunch", "9.50", null, LocalDate.now()));

        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getPropertyPath().toString()).isEqualTo("category");
    }

    @Test
    void zeroOrNegativeAmountIsRejected() {
        Set<ConstraintViolation<CreateExpenseRequest>> violations =
                validator.validate(createRequest("Lunch", "0", ExpenseCategory.RESTAURANTS, LocalDate.now()));

        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getPropertyPath().toString()).isEqualTo("amount");
    }

    @Test
    void futureDateIsRejected() {
        Set<ConstraintViolation<CreateExpenseRequest>> violations =
                validator.validate(createRequest(
                        "Lunch", "9.50", ExpenseCategory.RESTAURANTS, LocalDate.now().plusDays(1)));

        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getPropertyPath().toString()).isEqualTo("date");
    }

    @Test
    void toEntityCopiesAllFields() {
        CreateExpenseRequest request = createRequest(
                "Lunch", "9.50", ExpenseCategory.RESTAURANTS, LocalDate.of(2026, 11, 2));

        Expense entity = request.toEntity();

        assertThat(entity.getId()).isNull();
        assertThat(entity.getDescription()).isEqualTo("Lunch");
        assertThat(entity.getAmount()).isEqualByComparingTo(new BigDecimal("9.50"));
        assertThat(entity.getCategory()).isEqualTo(ExpenseCategory.RESTAURANTS);
        assertThat(entity.getDate()).isEqualTo(LocalDate.of(2026, 11, 2));
    }
}
