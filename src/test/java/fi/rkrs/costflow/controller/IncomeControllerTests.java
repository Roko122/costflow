package fi.rkrs.costflow.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fi.rkrs.costflow.dto.response.IncomeResponse;
import fi.rkrs.costflow.exception.IncomeNotFoundException;
import fi.rkrs.costflow.model.IncomeSource;
import fi.rkrs.costflow.service.IncomeService;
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

@WebMvcTest(IncomeController.class)
class IncomeControllerTests {

    private static final UUID ID = UUID.randomUUID();
    private static final LocalDate DATE = LocalDate.of(2026, 11, 2);
    private static final IncomeSource SOURCE = IncomeSource.SALARY;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IncomeService incomeService;

    private IncomeResponse response(String description, String amount) {
        return new IncomeResponse(ID, description, new BigDecimal(amount), SOURCE, DATE);
    }

    private String requestJson(String description, String amount, String date) {
        return """
                {"description":"%s","amount":"%s","source":"%s","date":"%s"}
                """.formatted(description, amount, SOURCE, date);
    }

    @Test
    void createReturns201WithCreatedIncome() throws Exception {
        when(incomeService.create(any())).thenReturn(response("Monthly salary", "2500.00"));

        mockMvc.perform(post("/api/v1/incomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson("Monthly salary", "2500.00", "2026-11-02")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ID.toString()))
                .andExpect(jsonPath("$.description").value("Monthly salary"))
                .andExpect(jsonPath("$.amount").value(2500.00))
                .andExpect(jsonPath("$.source").value("SALARY"))
                .andExpect(jsonPath("$.date").value("2026-11-02"));
    }

    @Test
    void createWithInvalidBodyReturns400() throws Exception {
        mockMvc.perform(post("/api/v1/incomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson("", "-1", "2026-11-02")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("amount: must be greater than 0")))
                .andExpect(jsonPath("$.message").value(containsString("description: must not be blank")));
    }

    @Test
    void createWithMoreThanTwoDecimalsReturns400() throws Exception {
        mockMvc.perform(post("/api/v1/incomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson("Monthly salary", "1.214335", "2026-11-02")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Validation failed: amount: must have at most 2 decimal places"));
    }

    @Test
    void createWithTooLongDescriptionReturns400() throws Exception {
        mockMvc.perform(post("/api/v1/incomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson("a".repeat(256), "2500.00", "2026-11-02")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Validation failed: description: must be at most 255 characters"));
    }

    @Test
    void createWithFutureDateReturns400() throws Exception {
        mockMvc.perform(post("/api/v1/incomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson("Monthly salary", "2500.00", "2099-01-01")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Validation failed: date: must be a date in the past or in the present"));
    }

    @Test
    void createWithUnknownSourceReturns400() throws Exception {
        mockMvc.perform(post("/api/v1/incomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"Salary\",\"amount\":\"2500.00\",\"source\":\"FOO\",\"date\":\"2026-11-02\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "The request body is missing or malformed. Provide a valid JSON payload that matches the expected schema."));
    }

    @Test
    void getAllWithUnknownSourceParamReturns400() throws Exception {
        mockMvc.perform(get("/api/v1/incomes").param("source", "FOO"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Invalid value for parameter 'source'. Expected type: IncomeSource."));
    }

    @Test
    void getAllReturns200WithAllIncomes() throws Exception {
        when(incomeService.getAll()).thenReturn(List.of(response("Monthly salary", "2500.00")));

        mockMvc.perform(get("/api/v1/incomes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(ID.toString()))
                .andExpect(jsonPath("$[0].description").value("Monthly salary"));
    }

    @Test
    void getAllBySourceReturnsFilteredIncomes() throws Exception {
        when(incomeService.getBySource(SOURCE)).thenReturn(List.of(response("Monthly salary", "2500.00")));

        mockMvc.perform(get("/api/v1/incomes").param("source", "SALARY"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].source").value("SALARY"));

        verify(incomeService).getBySource(SOURCE);
    }

    @Test
    void getAllByDateRangeReturnsFilteredIncomes() throws Exception {
        LocalDate start = LocalDate.of(2026, 10, 1);
        LocalDate end = LocalDate.of(2026, 10, 31);
        when(incomeService.getByDateBetween(start, end)).thenReturn(List.of(response("Rent", "800.00")));

        mockMvc.perform(get("/api/v1/incomes")
                        .param("startDate", "2026-10-01")
                        .param("endDate", "2026-10-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].date").value("2026-11-02"));

        verify(incomeService).getByDateBetween(start, end);
    }

    @Test
    void getAllBySourceAndDateRangeReturnsFilteredIncomes() throws Exception {
        LocalDate start = LocalDate.of(2026, 10, 1);
        LocalDate end = LocalDate.of(2026, 10, 31);
        when(incomeService.getBySourceAndDateBetween(SOURCE, start, end))
                .thenReturn(List.of(response("Monthly salary", "2500.00")));

        mockMvc.perform(get("/api/v1/incomes")
                        .param("source", "SALARY")
                        .param("startDate", "2026-10-01")
                        .param("endDate", "2026-10-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].source").value("SALARY"));

        verify(incomeService).getBySourceAndDateBetween(SOURCE, start, end);
    }

    @Test
    void getAllWithInvalidDateRangeReturns400() throws Exception {
        when(incomeService.getByDateBetween(LocalDate.of(2026, 11, 30), LocalDate.of(2026, 11, 1)))
                .thenThrow(new IllegalArgumentException("Start date cannot be after end date"));

        mockMvc.perform(get("/api/v1/incomes")
                        .param("startDate", "2026-11-30")
                        .param("endDate", "2026-11-01"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllWithOnlyStartDateReturns400() throws Exception {
        mockMvc.perform(get("/api/v1/incomes")
                        .param("startDate", "2026-10-01"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Both startDate and endDate must be provided together"));
    }

    @Test
    void getAllWithOnlyEndDateReturns400() throws Exception {
        mockMvc.perform(get("/api/v1/incomes")
                        .param("endDate", "2026-10-31"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Both startDate and endDate must be provided together"));
    }

    @Test
    void getAllWithSourceAndOnlyStartDateReturns400() throws Exception {
        mockMvc.perform(get("/api/v1/incomes")
                        .param("source", "SALARY")
                        .param("startDate", "2026-10-01"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Both startDate and endDate must be provided together"));
    }

    @Test
    void getByIdReturns200WithIncome() throws Exception {
        when(incomeService.getById(ID)).thenReturn(response("Monthly salary", "2500.00"));

        mockMvc.perform(get("/api/v1/incomes/{id}", ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID.toString()));
    }

    @Test
    void getByIdWithUnknownIdReturns404() throws Exception {
        when(incomeService.getById(ID)).thenThrow(new IncomeNotFoundException(ID));

        mockMvc.perform(get("/api/v1/incomes/{id}", ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Income not found with id: " + ID));
    }

    @Test
    void updateReturns200WithUpdatedIncome() throws Exception {
        when(incomeService.update(eq(ID), any())).thenReturn(response("Dividends", "320.00"));

        mockMvc.perform(put("/api/v1/incomes/{id}", ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson("Dividends", "320.00", "2026-11-02")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Dividends"))
                .andExpect(jsonPath("$.amount").value(320.00));
    }

    @Test
    void updateWithUnknownIdReturns404() throws Exception {
        when(incomeService.update(eq(ID), any())).thenThrow(new IncomeNotFoundException(ID));

        mockMvc.perform(put("/api/v1/incomes/{id}", ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson("Dividends", "320.00", "2026-11-02")))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteReturns204() throws Exception {
        mockMvc.perform(delete("/api/v1/incomes/{id}", ID))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(incomeService).delete(ID);
    }

    @Test
    void deleteWithUnknownIdReturns404() throws Exception {
        doThrow(new IncomeNotFoundException(ID)).when(incomeService).delete(ID);

        mockMvc.perform(delete("/api/v1/incomes/{id}", ID))
                .andExpect(status().isNotFound());
    }
}
