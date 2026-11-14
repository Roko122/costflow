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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IncomeService {

    private final IncomeRepository incomeRepository;

    public IncomeService(IncomeRepository incomeRepository) {
        this.incomeRepository = incomeRepository;
    }

    @Transactional
    public IncomeResponse create(CreateIncomeRequest request) {
        Income saved = incomeRepository.save(request.toEntity());
        return IncomeResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<IncomeResponse> getAll() {
        return incomeRepository.findAll().stream()
                .map(IncomeResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public IncomeResponse getById(UUID id) {
        Income income = incomeRepository.findById(id)
                .orElseThrow(() -> new IncomeNotFoundException(id));
        return IncomeResponse.from(income);
    }

    @Transactional
    public IncomeResponse update(UUID id, CreateIncomeRequest request) {
        Income income = incomeRepository.findById(id)
                .orElseThrow(() -> new IncomeNotFoundException(id));
        income.setDescription(request.description());
        income.setAmount(request.amount());
        income.setSource(request.source());
        income.setDate(request.date());
        return IncomeResponse.from(incomeRepository.save(income));
    }

    @Transactional
    public void delete(UUID id) {
        if (!incomeRepository.existsById(id)) {
            throw new IncomeNotFoundException(id);
        }
        incomeRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<IncomeResponse> getBySource(IncomeSource source) {
        return incomeRepository.findBySource(source).stream()
                .map(IncomeResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<IncomeResponse> getByDateBetween(LocalDate startDate, LocalDate endDate) {
        validateDateRange(startDate, endDate);
        return incomeRepository.findByDateBetween(startDate, endDate).stream()
                .map(IncomeResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<IncomeResponse> getBySourceAndDateBetween(IncomeSource source, LocalDate startDate, LocalDate endDate) {
        validateDateRange(startDate, endDate);
        return incomeRepository.findBySourceAndDateBetween(source, startDate, endDate).stream()
                .map(IncomeResponse::from)
                .toList();
    }

    private void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
    }
}
