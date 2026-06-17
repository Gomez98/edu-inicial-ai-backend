package pe.edu.inicial.ai.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.inicial.ai.domain.HeatmapEntry;

import java.util.List;
import java.util.Optional;

public interface HeatmapEntryRepository extends JpaRepository<HeatmapEntry, Long> {
    @Query("""
            select e from HeatmapEntry e
            join fetch e.student s
            join fetch e.competency c
            where e.evaluation.id = :evaluationId
            order by s.fullName asc, c.area asc, c.name asc
            """)
    List<HeatmapEntry> findByEvaluationIdOrderByStudentFullNameAscCompetencyAreaAscCompetencyNameAsc(@Param("evaluationId") Long evaluationId);

    @Query("""
            select e from HeatmapEntry e
            where e.evaluation.id = :evaluationId
              and e.student.id = :studentId
              and e.competency.id = :competencyId
            """)
    Optional<HeatmapEntry> findByEvaluationIdAndStudentIdAndCompetencyId(@Param("evaluationId") Long evaluationId,
                                                                         @Param("studentId") Long studentId,
                                                                         @Param("competencyId") Long competencyId);

    long countByEvaluationId(Long evaluationId);
}
