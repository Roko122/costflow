package fi.rkrs.costflow.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import fi.rkrs.costflow.dto.request.CreateIncomeRequest;
import fi.rkrs.costflow.dto.response.IncomeResponse;
import fi.rkrs.costflow.exception.IncomeNotFoundException;
import fi.rkrs.costflow.model.Income;
import fi.rkrs.costflow.model.IncomeSource;
import fi.rkrs.costflow.repository.IncomeRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class IncomeServiceTests {

    private static final LocalDate DATE = LocalDate.of(2026, 11, 2);
    private static final BigDecimal AMOUNT = new BigDecimal("2500.00");
    private static final IncomeSource SOURCE = IncomeSource.SALARY;
    private static final String DESCRIPTION = "Monthly salary";

    @Mock
    private IncomeRepository incomeRepository;

    @InjectMocks
    private IncomeService incomeService;

    private Income income(UUID id, String description, String amount, IncomeSource source, LocalDate date) {
        return new Income(id, description, new BigDecimal(amount), source, date);
    }

    private CreateIncomeRequest createRequest() {
        return new CreateIncomeRequest(DESCRIPTION, AMOUNT, SOURCE, DATE);
    }

    @Test
    void createSavesIncomeAndReturnsMappedResponse() {
        UUID id = UUID.randomUUID();
        when(incomeRepository.save(any(Income.class)))
                .thenReturn(income(id, DESCRIPTION, "2500.00", SOURCE, DATE));

        IncomeResponse response = incomeService.create(createRequest());

        assertThat(response.id()).isEqualTo(id);
        assertThat(response.description()).isEqualTo(DESCRIPTION);
        assertThat(response.amount()).isEqualByComparingTo(AMOUNT);
        assertThat(response.source()).isEqualTo(SOURCE);
        assertThat(response.date()).isEqualTo(DATE);
        verify(incomeRepository).save(any(Income.class));
    }

    @Test
    void getAllReturnsAllIncomesAsResponses() {
        Income first = income(UUID.randomUUID(), "Monthly salary", "2500.00", IncomeSource.SALARY, DATE);
        Income second = income(UUID.randomUUID(), "Dividends", "120.50", IncomeSource.INVESTMENTS, DATE);
        when(incomeRepository.findAll()).thenReturn(List.of(first, second));

        List<IncomeResponse> result = incomeService.getAll();

        assertThat(result).hasSize(2);
        assertThat(result.getFirst().description()).isEqualTo("Monthly salary");
        assertThat(result.getLast().description()).isEqualTo("Dividends");
    }

    @Test
    void getByIdReturnsMappedResponseWhenIncomeExists() {
        UUID id = UUID.randomUUID();
        when(incomeRepository.findById(id))
                .thenReturn(Optional.of(income(id, DESCRIPTION, "2500.00", SOURCE, DATE)));

        IncomeResponse response = incomeService.getById(id);

        assertThat(response.id()).isEqualTo(id);
        assertThat(response.description()).isEqualTo(DESCRIPTION);
    }

    @Test
    void getByIdThrowsIncomeNotFoundExceptionWhenIncomeDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(incomeRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> incomeService.getById(id))
                .isInstanceOf(IncomeNotFoundException.class)
                .hasMessageContaining(id.toString());
    }

    @Test
    void updateChangesAllFieldsAndReturnsMappedResponse() {
        UUID id = UUID.randomUUID();
        Income existing = income(id, "Old", "1.00", IncomeSource.GIFT, DATE.minusDays(1));
        when(incomeRepository.findById(id)).thenReturn(Optional.of(existing));
        when(incomeRepository.save(existing))
                .thenReturn(income(id, DESCRIPTION, "2500.00", SOURCE, DATE));

        IncomeResponse response = incomeService.update(id, createRequest());

        assertThat(response.id()).isEqualTo(id);
        assertThat(existing.getDescription()).isEqualTo(DESCRIPTION);
        assertThat(existing.getAmount()).isEqualByComparingTo(AMOUNT);
        assertThat(existing.getSource()).isEqualTo(SOURCE);
        assertThat(existing.getDate()).isEqualTo(DATE);
        verify(incomeRepository).save(existing);
    }

    @Test
    void updateThrowsIncomeNotFoundExceptionWhenIncomeDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(incomeRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> incomeService.update(id, createRequest()))
                .isInstanceOf(IncomeNotFoundException.class)
                .hasMessageContaining(id.toString());
        verify(incomeRepository, never()).save(any(Income.class));
    }

    @Test
    void deleteRemovesIncomeWhenIncomeExists() {
        UUID id = UUID.randomUUID();
        when(incomeRepository.existsById(id)).thenReturn(true);

        incomeService.delete(id);

        verify(incomeRepository).deleteById(id);
    }

    @Test
    void deleteThrowsIncomeNotFoundExceptionWhenIncomeDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(incomeRepository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> incomeService.delete(id))
                .isInstanceOf(IncomeNotFoundException.class)
                .hasMessageContaining(id.toString());
        verify(incomeRepository, never()).deleteById(id);
    }

    @Test
    void getBySourceReturnsOnlyIncomesFromThatSource() {
        Income salary = income(UUID.randomUUID(), "Monthly salary", "2500.00", IncomeSource.SALARY, DATE);
        when(incomeRepository.findBySource(IncomeSource.SALARY)).thenReturn(List.of(salary));

        List<IncomeResponse> result = incomeService.getBySource(IncomeSource.SALARY);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().source()).isEqualTo(IncomeSource.SALARY);
    }

    @Test
    void getBySourceReturnsEmptyListWhenNoIncomesFromSource() {
        when(incomeRepository.findBySource(IncomeSource.GIFT)).thenReturn(List.of());

        List<IncomeResponse> result = incomeService.getBySource(IncomeSource.GIFT);

        assertThat(result).isEmpty();
    }

    @Test
    void getByDateBetweenReturnsIncomesWithinRange() {
        Income first = income(UUID.randomUUID(), "Monthly salary", "2500.00", IncomeSource.SALARY, LocalDate.of(2026, 11, 1));
        Income second = income(UUID.randomUUID(), "Rent", "800.00", IncomeSource.RENTAL_INCOME, LocalDate.of(2026, 11, 15));
        when(incomeRepository.findByDateBetween(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)))
                .thenReturn(List.of(first, second));

        List<IncomeResponse> result = incomeService.getByDateBetween(
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30));

        assertThat(result).hasSize(2);
    }

    @Test
    void getByDateBetweenThrowsIllegalArgumentExceptionWhenStartIsAfterEnd() {
        assertThatThrownBy(() -> incomeService.getByDateBetween(
                LocalDate.of(2026, 11, 30), LocalDate.of(2026, 11, 1)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Start date cannot be after end date");
        verifyNoInteractions(incomeRepository);
    }
}
