package pe.edu.inicial.ai.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.inicial.ai.domain.StudentGrade;

import java.util.List;

public interface StudentGradeRepository extends JpaRepository<StudentGrade, Long> {
    List<StudentGrade> findByStudentIdOrderByEvaluationDateDescCreatedAtDesc(Long studentId);


    List<StudentGrade> findByStudentIdAndCompetencyId(Long studentId, Long competencyId);

}
