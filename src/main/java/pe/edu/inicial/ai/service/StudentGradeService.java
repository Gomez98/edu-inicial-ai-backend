package pe.edu.inicial.ai.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.inicial.ai.domain.Competency;
import pe.edu.inicial.ai.domain.StudentGrade;
import pe.edu.inicial.ai.dto.StudentGradeDtos.StudentGradeRequest;
import pe.edu.inicial.ai.dto.StudentGradeDtos.StudentGradeResponse;
import pe.edu.inicial.ai.repository.CompetencyRepository;
import pe.edu.inicial.ai.repository.StudentGradeRepository;

import java.util.List;

@Service
public class StudentGradeService {
    private final StudentGradeRepository studentGradeRepository;
    private final CompetencyRepository competencyRepository;
    private final StudentService studentService;

    public StudentGradeService(StudentGradeRepository studentGradeRepository,
                               CompetencyRepository competencyRepository,
                               StudentService studentService) {
        this.studentGradeRepository = studentGradeRepository;
        this.competencyRepository = competencyRepository;
        this.studentService = studentService;
    }

    @Transactional(readOnly = true)
    public List<StudentGradeResponse> listByStudent(Long studentId) {
        return studentGradeRepository.findByStudentIdOrderByEvaluationDateDescCreatedAtDesc(studentId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public StudentGradeResponse create(StudentGradeRequest request) {
        var student = studentService.getEntity(request.studentId());
        var competency = competencyRepository.findById(request.competencyId())
                .orElseThrow(() -> new NotFoundException("Competencia no encontrada: " + request.competencyId()));

        var grade = new StudentGrade(
                student,
                competency,
                request.period(),
                request.evaluationDate(),
                request.grade(),
                request.teacherComment()
        );
        return toResponse(studentGradeRepository.save(grade));
    }

    private StudentGradeResponse toResponse(StudentGrade grade) {
        Competency competency = grade.getCompetency();
        return new StudentGradeResponse(
                grade.getId(),
                grade.getStudent().getId(),
                competency.getId(),
                competency.getArea(),
                competency.getName(),
                grade.getPeriod(),
                grade.getEvaluationDate(),
                grade.getGrade(),
                grade.getTeacherComment(),
                grade.getCreatedAt()
        );
    }
}
