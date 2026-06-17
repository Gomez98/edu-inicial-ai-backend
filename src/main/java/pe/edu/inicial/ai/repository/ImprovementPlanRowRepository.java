package pe.edu.inicial.ai.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.inicial.ai.domain.ImprovementPlanRow;

import java.util.List;

public interface ImprovementPlanRowRepository extends JpaRepository<ImprovementPlanRow, Long> {
    List<ImprovementPlanRow> findByEvaluationIdOrderByAreaAscIdAsc(Long evaluationId);

    void deleteByEvaluationId(Long evaluationId);
}
