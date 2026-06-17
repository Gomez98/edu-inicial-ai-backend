package pe.edu.inicial.ai.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.inicial.ai.domain.EvaluationAnalysis;

import java.util.List;

public interface EvaluationAnalysisRepository extends JpaRepository<EvaluationAnalysis, Long> {
    @Query("""
            select a from EvaluationAnalysis a
            left join fetch a.competency c
            where a.evaluation.id = :evaluationId
            order by a.area asc, c.name asc
            """)
    List<EvaluationAnalysis> findByEvaluationIdOrderByAreaAscCompetencyNameAsc(@Param("evaluationId") Long evaluationId);

    void deleteByEvaluationId(Long evaluationId);
}
