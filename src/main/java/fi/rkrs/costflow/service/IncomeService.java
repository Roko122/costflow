package fi.rkrs.costflow.service;

import fi.rkrs.costflow.dto.request.CreateIncomeRequest;
import fi.rkrs.costflow.dto.response.IncomeResponse;
import fi.rkrs.costflow.exception.IncomeNotFoundException;
import fi.rkrs.costflow.model.Income;
import fi.rkrs.costflow.model.IncomeSource;
import fi.rkrs.costflow.repository.IncomeRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class IncomeService {

    private final IncomeRepository incomeRepository;

    public IncomeService(IncomeRepository incomeRepository) {
        this.incomeRepository = incomeRepository;
    }

    @Transactional
    public IncomeResponse create(CreateIncomeRequest request) {
        log.debug("Creating income source={} amount={} date={}",
                request.source(), request.amount(), request.date());
        Income saved = incomeRepository.save(request.toEntity());
        log.info("Created income id={} source={} amount={} date={}",
                saved.getId(), saved.getSource(), saved.getAmount(), saved.getDate());
        return IncomeResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<IncomeResponse> getAll() {
        log.debug("Fetching all incomes");
        List<IncomeResponse> incomes = incomeRepository.findAll().stream()
                .map(IncomeResponse::from)
                .toList();
        log.debug("Fetched {} incomes", incomes.size());
        return incomes;
    }

    @Transactional(readOnly = true)
    public IncomeResponse getById(UUID id) {
        log.debug("Fetching income id={}", id);
        Income income = incomeRepository.findById(id)
                .orElseThrow(() -> new IncomeNotFoundException(id));
        return IncomeResponse.from(income);
    }

    @Transactional
    public IncomeResponse update(UUID id, CreateIncomeRequest request) {
        log.debug("Updating income id={} source={} amount={} date={}",
                id, request.source(), request.amount(), request.date());
        Income income = incomeRepository.findById(id)
                .orElseThrow(() -> new IncomeNotFoundException(id));
        income.setDescription(request.description());
        income.setAmount(request.amount());
        income.setSource(request.source());
        income.setDate(request.date());
        IncomeResponse updated = IncomeResponse.from(incomeRepository.save(income));
        log.info("Updated income id={} source={} amount={} date={}",
                updated.id(), updated.source(), updated.amount(), updated.date());
        return updated;
    }

    @Transactional
    public void delete(UUID id) {
        log.debug("Deleting income id={}", id);
        if (!incomeRepository.existsById(id)) {
            throw new IncomeNotFoundException(id);
        }
        incomeRepository.deleteById(id);
        log.info("Deleted income id={}", id);
    }

    @Transactional(readOnly = true)
    public List<IncomeResponse> getBySource(IncomeSource source) {
        log.debug("Fetching incomes by source={}", source);
        List<IncomeResponse> incomes = incomeRepository.findBySource(source).stream()
                .map(IncomeResponse::from)
                .toList();
        log.debug("Fetched {} incomes for source={}", incomes.size(), source);
        return incomes;
    }

    @Transactional(readOnly = true)
    public List<IncomeResponse> getByDateBetween(LocalDate startDate, LocalDate endDate) {
        log.debug("Fetching incomes between startDate={} and endDate={}", startDate, endDate);
        validateDateRange(startDate, endDate);
        List<IncomeResponse> incomes = incomeRepository.findByDateBetween(startDate, endDate).stream()
                .map(IncomeResponse::from)
                .toList();
        log.debug("Fetched {} incomes for the requested date range", incomes.size());
        return incomes;
    }

    @Transactional(readOnly = true)
    public List<IncomeResponse> getBySourceAndDateBetween(IncomeSource source, LocalDate startDate, LocalDate endDate) {
        log.debug("Fetching incomes by source={} between startDate={} and endDate={}",
                source, startDate, endDate);
        validateDateRange(startDate, endDate);
        List<IncomeResponse> incomes = incomeRepository.findBySourceAndDateBetween(source, startDate, endDate).stream()
                .map(IncomeResponse::from)
                .toList();
        log.debug("Fetched {} incomes for source={} in the requested date range",
                incomes.size(), source);
        return incomes;
    }

    private void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            log.warn("Rejected invalid income date range: startDate={} is after endDate={}",
                    startDate, endDate);
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
    }
}
