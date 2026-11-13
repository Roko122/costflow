package fi.rkrs.costflow.repository;

import fi.rkrs.costflow.model.Income;
import fi.rkrs.costflow.model.IncomeSource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface IncomeRepository extends JpaRepository<Income, UUID> {

    List<Income> findBySource(IncomeSource source);

    List<Income> findByDateBetween(LocalDate startDate, LocalDate endDate);

    List<Income> findBySourceAndDateBetween(IncomeSource source, LocalDate startDate, LocalDate endDate);
}
