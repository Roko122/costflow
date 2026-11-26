package fi.rkrs.costflow.dto.response;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

class ErrorResponseTests {

    @Test
    void ofCopiesStatusReasonAndMessage() {
        ErrorResponse response = ErrorResponse.of(HttpStatus.NOT_FOUND, "Expense not found");

        assertThat(response.status()).isEqualTo(404);
        assertThat(response.error()).isEqualTo("Not Found");
        assertThat(response.message()).isEqualTo("Expense not found");
    }
}
