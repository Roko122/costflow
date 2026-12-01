package fi.rkrs.costflow.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fi.rkrs.costflow.dto.response.ExpenseResponse;
import fi.rkrs.costflow.exception.ExpenseNotFoundException;
import fi.rkrs.costflow.model.ExpenseCategory;
import fi.rkrs.costflow.service.ExpenseService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ExpenseController.class)
class ExpenseControllerTests {

    private static final UUID ID = UUID.randomUUID();
    private static final LocalDate DATE = LocalDate.of(2026, 11, 2);
    private static final ExpenseCategory CATEGORY = ExpenseCategory.RESTAURANTS;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ExpenseService expenseService;

    private ExpenseResponse response(String description, String amount) {
        return new ExpenseResponse(ID, description, new BigDecimal(amount), CATEGORY, DATE);
    }

    private String requestJson(String description, String amount, String date) {
        return """
                {"description":"%s","amount":"%s","category":"%s","date":"%s"}
                """.formatted(description, amount, CATEGORY, date);
    }

    @Test
    void createReturns201WithCreatedExpense() throws Exception {
        when(expenseService.create(any())).thenReturn(response("Lunch", "9.50"));

        mockMvc.perform(post("/api/v1/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson("Lunch", "9.50", "2026-11-02")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ID.toString()))
                .andExpect(jsonPath("$.description").value("Lunch"))
                .andExpect(jsonPath("$.amount").value(9.50))
                .andExpect(jsonPath("$.category").value("RESTAURANTS"))
                .andExpect(jsonPath("$.date").value("2026-11-02"));
    }

    @Test
    void createWithInvalidBodyReturns400() throws Exception {
        mockMvc.perform(post("/api/v1/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson("", "-1", "2026-11-02")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("amount: must be greater than 0")))
                .andExpect(jsonPath("$.message").value(containsString("description: must not be blank")));
    }

    @Test
    void createWithMoreThanTwoDecimalsReturns400() throws Exception {
        mockMvc.perform(post("/api/v1/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson("Lunch", "1.214335", "2026-11-02")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Validation failed: amount: must have at most 2 decimal places"));
    }

    @Test
    void createWithTooLongDescriptionReturns400() throws Exception {
        mockMvc.perform(post("/api/v1/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson("a".repeat(256), "9.50", "2026-11-02")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Validation failed: description: must be at most 255 characters"));
    }

    @Test
    void createWithZeroAmountReturns400() throws Exception {
        mockMvc.perform(post("/api/v1/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson("Lunch", "0", "2026-11-02")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Validation failed: amount: must be greater than 0"));
    }

    @Test
    void createWithFutureDateReturns400() throws Exception {
        mockMvc.perform(post("/api/v1/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson("Lunch", "9.50", "2099-01-01")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Validation failed: date: must be a date in the past or in the present"));
    }

    @Test
    void createWithUnknownCategoryReturns400() throws Exception {
        mockMvc.perform(post("/api/v1/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"Lunch\",\"amount\":\"9.50\",\"category\":\"FOO\",\"date\":\"2026-11-02\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "The request body is missing or malformed. Provide a valid JSON payload that matches the expected schema."));
    }

    @Test
    void getAllWithUnknownCategoryParamReturns400() throws Exception {
        mockMvc.perform(get("/api/v1/expenses").param("category", "FOO"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Invalid value for parameter 'category'. Expected type: ExpenseCategory."));
    }

    @Test
    void getAllReturns200WithAllExpenses() throws Exception {
        when(expenseService.getAll()).thenReturn(List.of(response("Lunch", "9.50")));

        mockMvc.perform(get("/api/v1/expenses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(ID.toString()))
                .andExpect(jsonPath("$[0].description").value("Lunch"));
    }

    @Test
    void getAllByCategoryReturnsFilteredExpenses() throws Exception {
        when(expenseService.getByCategory(CATEGORY)).thenReturn(List.of(response("Lunch", "9.50")));

        mockMvc.perform(get("/api/v1/expenses").param("category", "RESTAURANTS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].category").value("RESTAURANTS"));

        verify(expenseService).getByCategory(CATEGORY);
    }

    @Test
    void getAllByDateRangeReturnsFilteredExpenses() throws Exception {
        LocalDate start = LocalDate.of(2026, 10, 1);
        LocalDate end = LocalDate.of(2026, 10, 31);
        when(expenseService.getByDateBetween(start, end)).thenReturn(List.of(response("Groceries", "12.30")));

        mockMvc.perform(get("/api/v1/expenses")
                        .param("startDate", "2026-10-01")
                        .param("endDate", "2026-10-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].date").value("2026-11-02"));

        verify(expenseService).getByDateBetween(start, end);
    }

    @Test
    void getAllByCategoryAndDateRangeReturnsFilteredExpenses() throws Exception {
        LocalDate start = LocalDate.of(2026, 10, 1);
        LocalDate end = LocalDate.of(2026, 10, 31);
        when(expenseService.getByCategoryAndDateBetween(CATEGORY, start, end))
                .thenReturn(List.of(response("Lunch", "9.50")));

        mockMvc.perform(get("/api/v1/expenses")
                        .param("category", "RESTAURANTS")
                        .param("startDate", "2026-10-01")
                        .param("endDate", "2026-10-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].category").value("RESTAURANTS"));

        verify(expenseService).getByCategoryAndDateBetween(CATEGORY, start, end);
    }

    @Test
    void getAllWithInvalidDateRangeReturns400() throws Exception {
        when(expenseService.getByDateBetween(LocalDate.of(2026, 11, 30), LocalDate.of(2026, 11, 1)))
                .thenThrow(new IllegalArgumentException("Start date cannot be after end date"));

        mockMvc.perform(get("/api/v1/expenses")
                        .param("startDate", "2026-11-30")
                        .param("endDate", "2026-11-01"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllWithOnlyStartDateReturns400() throws Exception {
        mockMvc.perform(get("/api/v1/expenses")
                        .param("startDate", "2026-10-01"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Both startDate and endDate must be provided together"));
    }

    @Test
    void getAllWithOnlyEndDateReturns400() throws Exception {
        mockMvc.perform(get("/api/v1/expenses")
                        .param("endDate", "2026-10-31"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Both startDate and endDate must be provided together"));
    }

    @Test
    void getAllWithCategoryAndOnlyStartDateReturns400() throws Exception {
        mockMvc.perform(get("/api/v1/expenses")
                        .param("category", "RESTAURANTS")
                        .param("startDate", "2026-10-01"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Both startDate and endDate must be provided together"));
    }

    @Test
    void getByIdReturns200WithExpense() throws Exception {
        when(expenseService.getById(ID)).thenReturn(response("Lunch", "9.50"));

        mockMvc.perform(get("/api/v1/expenses/{id}", ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID.toString()));
    }

    @Test
    void getByIdWithUnknownIdReturns404() throws Exception {
        when(expenseService.getById(ID)).thenThrow(new ExpenseNotFoundException(ID));

        mockMvc.perform(get("/api/v1/expenses/{id}", ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Expense not found with id: " + ID));
    }

    @Test
    void updateReturns200WithUpdatedExpense() throws Exception {
        when(expenseService.update(eq(ID), any())).thenReturn(response("Dinner", "21.00"));

        mockMvc.perform(put("/api/v1/expenses/{id}", ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson("Dinner", "21.00", "2026-11-02")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Dinner"))
                .andExpect(jsonPath("$.amount").value(21.00));
    }

    @Test
    void updateWithUnknownIdReturns404() throws Exception {
        when(expenseService.update(eq(ID), any())).thenThrow(new ExpenseNotFoundException(ID));

        mockMvc.perform(put("/api/v1/expenses/{id}", ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson("Dinner", "21.00", "2026-11-02")))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteReturns204() throws Exception {
        mockMvc.perform(delete("/api/v1/expenses/{id}", ID))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(expenseService).delete(ID);
    }

    @Test
    void deleteWithUnknownIdReturns404() throws Exception {
        org.mockito.Mockito.doThrow(new ExpenseNotFoundException(ID)).when(expenseService).delete(ID);

        mockMvc.perform(delete("/api/v1/expenses/{id}", ID))
                .andExpect(status().isNotFound());
    }
}
