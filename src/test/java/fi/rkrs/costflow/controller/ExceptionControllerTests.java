package fi.rkrs.costflow.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fi.rkrs.costflow.exception.ExpenseNotFoundException;
import fi.rkrs.costflow.exception.IncomeNotFoundException;
import fi.rkrs.costflow.service.ExpenseService;
import fi.rkrs.costflow.service.IncomeService;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest({ExpenseController.class, IncomeController.class})
class ExceptionControllerTests {

    private static final UUID MISSING_ID = UUID.fromString("00000000-0000-0000-0000-000000000000");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ExpenseService expenseService;

    @MockitoBean
    private IncomeService incomeService;

    @Test
    void missingExpenseReturnsConsistent404Response() throws Exception {
        when(expenseService.getById(MISSING_ID)).thenThrow(new ExpenseNotFoundException(MISSING_ID));

        mockMvc.perform(get("/api/v1/expenses/{id}", MISSING_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Expense not found with id: " + MISSING_ID));
    }

    @Test
    void missingIncomeReturnsConsistent404Response() throws Exception {
        when(incomeService.getById(MISSING_ID)).thenThrow(new IncomeNotFoundException(MISSING_ID));

        mockMvc.perform(get("/api/v1/incomes/{id}", MISSING_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Income not found with id: " + MISSING_ID));
    }

    @Test
    void validationErrorReturnsConsistent400Response() throws Exception {
        mockMvc.perform(post("/api/v1/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"\",\"amount\":\"-1\",\"category\":\"OTHER\",\"date\":\"2026-11-02\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("Validation failed: ")))
                .andExpect(jsonPath("$.message").value(containsString("amount: must be greater than 0")))
                .andExpect(jsonPath("$.message").value(containsString("description: must not be blank")));
    }

    @Test
    void invalidDateParameterReturns400Response() throws Exception {
        mockMvc.perform(get("/api/v1/expenses").param("startDate", "not-a-date"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Invalid value for parameter 'startDate'. Expected type: LocalDate."));
    }

    @Test
    void unknownPathReturns404Response() throws Exception {
        mockMvc.perform(get("/api/v1/nothing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No resource was found for path '/api/v1/nothing'."));
    }

    @Test
    void unsupportedMethodReturns405Response() throws Exception {
        mockMvc.perform(get("/api/v1/expenses/{id}", MISSING_ID).with(request -> {
                    request.setMethod("PATCH");
                    return request;
                }))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.message").value(
                        "HTTP method PATCH is not supported for this endpoint. Allowed methods: DELETE, GET, PUT."));
    }

    @Test
    void unexpectedExceptionReturns500ResponseWithoutCrashing() throws Exception {
        when(expenseService.getById(eq(MISSING_ID))).thenThrow(new RuntimeException("database exploded"));

        mockMvc.perform(get("/api/v1/expenses/{id}", MISSING_ID))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.error").value("Internal Server Error"))
                .andExpect(jsonPath("$.message").value(
                        "An unexpected internal server error occurred. Please try again later."));
    }
}
