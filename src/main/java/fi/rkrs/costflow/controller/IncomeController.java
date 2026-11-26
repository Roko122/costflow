package fi.rkrs.costflow.controller;

import fi.rkrs.costflow.dto.request.CreateIncomeRequest;
import fi.rkrs.costflow.dto.response.IncomeResponse;
import fi.rkrs.costflow.model.IncomeSource;
import fi.rkrs.costflow.service.IncomeService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/incomes")
public class IncomeController {

    private final IncomeService incomeService;

    public IncomeController(IncomeService incomeService) {
        this.incomeService = incomeService;
    }

    @GetMapping
    public ResponseEntity<List<IncomeResponse>> getAll(
            @RequestParam(required = false) IncomeSource source,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        validateDateParameters(startDate, endDate);
        List<IncomeResponse> incomes;
        if (source != null && startDate != null && endDate != null) {
            incomes = incomeService.getBySourceAndDateBetween(source, startDate, endDate);
        } else if (source != null) {
            incomes = incomeService.getBySource(source);
        } else if (startDate != null && endDate != null) {
            incomes = incomeService.getByDateBetween(startDate, endDate);
        } else {
            incomes = incomeService.getAll();
        }
        return ResponseEntity.ok(incomes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<IncomeResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(incomeService.getById(id));
    }

    @PostMapping
    public ResponseEntity<IncomeResponse> create(@Valid @RequestBody CreateIncomeRequest request) {
        IncomeResponse created = incomeService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<IncomeResponse> update(
            @PathVariable UUID id, @Valid @RequestBody CreateIncomeRequest request) {
        return ResponseEntity.ok(incomeService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        incomeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private void validateDateParameters(LocalDate startDate, LocalDate endDate) {
        if ((startDate == null) != (endDate == null)) {
            throw new IllegalArgumentException("Both startDate and endDate must be provided together");
        }
    }
}
