package pe.edu.inicial.ai.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.inicial.ai.domain.BimestralEvaluation;

import java.util.List;

public interface BimestralEvaluationRepository extends JpaRepository<BimestralEvaluation, Long> {
    List<BimestralEvaluation> findAllByOrderBySchoolYearDescCreatedAtDesc();
}
