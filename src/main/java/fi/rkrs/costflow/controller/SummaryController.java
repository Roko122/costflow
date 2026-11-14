package fi.rkrs.costflow.controller;

import fi.rkrs.costflow.dto.response.SummaryResponse;
import fi.rkrs.costflow.service.SummaryService;
import java.time.LocalDate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/summary")
public class SummaryController {

    private final SummaryService summaryService;

    public SummaryController(SummaryService summaryService) {
        this.summaryService = summaryService;
    }

    @GetMapping
    public ResponseEntity<SummaryResponse> getSummary(
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        SummaryResponse summary;
        if (startDate != null && endDate != null) {
            summary = summaryService.getSummary(startDate, endDate);
        } else {
            summary = summaryService.getSummary();
        }
        return ResponseEntity.ok(summary);
    }
}
