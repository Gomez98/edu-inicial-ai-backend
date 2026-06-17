package pe.edu.inicial.ai.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.inicial.ai.domain.Competency;

import java.util.List;

public interface CompetencyRepository extends JpaRepository<Competency, Long> {

    List<Competency> findByMinAgeMonthsLessThanEqualAndMaxAgeMonthsGreaterThanEqualAndActiveTrue(
            Integer ageMonthsForMin,
            Integer ageMonthsForMax
    );
}