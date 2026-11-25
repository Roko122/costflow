package fi.rkrs.costflow.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fi.rkrs.costflow.dto.response.ExpenseResponse;
import fi.rkrs.costflow.dto.response.SummaryResponse;
import fi.rkrs.costflow.model.ExpenseCategory;
import fi.rkrs.costflow.model.IncomeSource;
import fi.rkrs.costflow.service.SummaryService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(SummaryController.class)
class SummaryControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SummaryService summaryService;

    private static final UUID BIGGEST_EXPENSE_ID = UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa6");

    private SummaryResponse summary() {
        return new SummaryResponse(
                new BigDecimal("1500.00"),
                new BigDecimal("88.70"),
                new BigDecimal("1411.30"),
                new BigDecimal("12.50"),
                new ExpenseResponse(
                        BIGGEST_EXPENSE_ID,
                        "Groceries",
                        new BigDecimal("45.50"),
                        ExpenseCategory.GROCERIES,
                        LocalDate.of(2026, 11, 2)),
                3,
                Map.of(
                        ExpenseCategory.RESTAURANTS, new BigDecimal("45.50"),
                        ExpenseCategory.ENTERTAINMENT, new BigDecimal("15.00")),
                Map.of(
                        IncomeSource.SALARY, new BigDecimal("1200.00"),
                        IncomeSource.BUSINESS, new BigDecimal("300.00")));
    }

    @Test
    void getSummaryReturns200WithFullSummary() throws Exception {
        when(summaryService.getSummary()).thenReturn(summary());

        mockMvc.perform(get("/api/v1/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalIncome").value(1500.00))
                .andExpect(jsonPath("$.totalExpenses").value(88.70))
                .andExpect(jsonPath("$.balance").value(1411.30))
                .andExpect(jsonPath("$.averageDailyExpense").value(12.50))
                .andExpect(jsonPath("$.biggestExpense.id").value(BIGGEST_EXPENSE_ID.toString()))
                .andExpect(jsonPath("$.biggestExpense.description").value("Groceries"))
                .andExpect(jsonPath("$.biggestExpense.amount").value(45.50))
                .andExpect(jsonPath("$.biggestExpense.category").value("GROCERIES"))
                .andExpect(jsonPath("$.biggestExpense.date").value("2026-11-02"))
                .andExpect(jsonPath("$.expenseCount").value(3))
                .andExpect(jsonPath("$.categoryTotals.RESTAURANTS").value(45.50))
                .andExpect(jsonPath("$.categoryTotals.ENTERTAINMENT").value(15.00))
                .andExpect(jsonPath("$.sourceTotals.SALARY").value(1200.00))
                .andExpect(jsonPath("$.sourceTotals.BUSINESS").value(300.00));

        verify(summaryService).getSummary();
    }

    @Test
    void getSummaryByDateRangeReturnsFilteredSummary() throws Exception {
        LocalDate start = LocalDate.of(2026, 10, 1);
        LocalDate end = LocalDate.of(2026, 10, 31);
        when(summaryService.getSummary(start, end)).thenReturn(summary());

        mockMvc.perform(get("/api/v1/summary")
                        .param("startDate", "2026-10-01")
                        .param("endDate", "2026-10-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(1411.30));

        verify(summaryService).getSummary(start, end);
    }

    @Test
    void getSummaryWithInvalidDateRangeReturns400() throws Exception {
        when(summaryService.getSummary(LocalDate.of(2026, 11, 30), LocalDate.of(2026, 11, 1)))
                .thenThrow(new IllegalArgumentException("Start date cannot be after end date"));

        mockMvc.perform(get("/api/v1/summary")
                        .param("startDate", "2026-11-30")
                        .param("endDate", "2026-11-01"))
                .andExpect(status().isBadRequest());
    }
}
