package fi.rkrs.costflow.repository;

import fi.rkrs.costflow.model.Income;
import fi.rkrs.costflow.model.IncomeSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class IncomeRepositoryTests {

    @Autowired
    private IncomeRepository incomeRepository;

    private Income createIncome(String description, String amount, IncomeSource source, LocalDate date) {
        return new Income(null, description, new BigDecimal(amount), source, date);
    }

    @Test
    void findBySourceReturnsOnlyIncomesFromThatSource() {
        incomeRepository.save(createIncome("Monthly salary", "3200.00", IncomeSource.SALARY, LocalDate.of(2026, 11, 1)));
        incomeRepository.save(createIncome("Freelance project", "450.00", IncomeSource.FREELANCE, LocalDate.of(2026, 11, 5)));
        incomeRepository.save(createIncome("Dividends", "120.50", IncomeSource.INVESTMENTS, LocalDate.of(2026, 11, 10)));

        List<Income> result = incomeRepository.findBySource(IncomeSource.SALARY);

        assertThat(result).hasSize(1);
        assertThat(result).allMatch(income -> income.getSource() == IncomeSource.SALARY);
    }

    @Test
    void findBySourceReturnsEmptyListWhenSourceNotFound() {
        incomeRepository.save(createIncome("Monthly salary", "3200.00", IncomeSource.SALARY, LocalDate.of(2026, 11, 1)));

        List<Income> result = incomeRepository.findBySource(IncomeSource.OTHER);

        assertThat(result).isEmpty();
    }

    @Test
    void findByDateBetweenReturnsOnlyIncomesWithinRange() {
        incomeRepository.save(createIncome("Monthly salary", "3200.00", IncomeSource.SALARY, LocalDate.of(2026, 11, 1)));
        incomeRepository.save(createIncome("Freelance project", "450.00", IncomeSource.FREELANCE, LocalDate.of(2026, 11, 15)));
        incomeRepository.save(createIncome("Dividends", "120.50", IncomeSource.INVESTMENTS, LocalDate.of(2026, 11, 30)));

        List<Income> result = incomeRepository.findByDateBetween(
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 15));

        assertThat(result).hasSize(2);
        assertThat(result).allMatch(income -> !income.getDate().isBefore(LocalDate.of(2026, 11, 1)));
        assertThat(result).allMatch(income -> !income.getDate().isAfter(LocalDate.of(2026, 11, 15)));
    }

    @Test
    void findByDateBetweenIsInclusiveOnBothBoundaries() {
        incomeRepository.save(createIncome("Monthly salary", "3200.00", IncomeSource.SALARY, LocalDate.of(2026, 11, 1)));
        incomeRepository.save(createIncome("Dividends", "120.50", IncomeSource.INVESTMENTS, LocalDate.of(2026, 11, 30)));

        List<Income> result = incomeRepository.findByDateBetween(
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30));

        assertThat(result).hasSize(2);
    }

    @Test
    void findBySourceAndDateBetweenReturnsIncomesMatchingBothCriteria() {
        incomeRepository.save(createIncome("Monthly salary", "3200.00", IncomeSource.SALARY, LocalDate.of(2026, 11, 5)));
        incomeRepository.save(createIncome("Freelance project", "450.00", IncomeSource.FREELANCE, LocalDate.of(2026, 11, 10)));
        incomeRepository.save(createIncome("Second salary entry", "500.00", IncomeSource.SALARY, LocalDate.of(2026, 11, 20)));

        List<Income> result = incomeRepository.findBySourceAndDateBetween(
                IncomeSource.SALARY, LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 10));

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getDescription()).isEqualTo("Monthly salary");
    }

    @Test
    void savedIncomeHasGeneratedUuidId() {
        Income saved = incomeRepository.save(createIncome("Monthly salary", "3200.00", IncomeSource.SALARY, LocalDate.of(2026, 11, 5)));

        assertThat(saved.getId()).isNotNull();
        assertThat(incomeRepository.findById(saved.getId())).isPresent();
    }
}
