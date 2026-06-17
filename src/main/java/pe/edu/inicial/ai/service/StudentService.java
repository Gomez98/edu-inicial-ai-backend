package pe.edu.inicial.ai.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.inicial.ai.domain.Student;
import pe.edu.inicial.ai.dto.StudentDtos.StudentRequest;
import pe.edu.inicial.ai.dto.StudentDtos.StudentResponse;
import pe.edu.inicial.ai.repository.StudentRepository;

import java.util.List;

@Service
public class StudentService {
    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> list() {
        return studentRepository.findByActiveTrueOrderByFullNameAsc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Student> listActiveEntities() {
        return studentRepository.findByActiveTrueOrderByFullNameAsc();
    }

    @Transactional(readOnly = true)
    public Student getEntity(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Alumno no encontrado: " + id));
    }

    @Transactional(readOnly = true)
    public StudentResponse find(Long id) {
        return toResponse(getEntity(id));
    }

    @Transactional
    public StudentResponse create(StudentRequest request) {
        Student student = new Student(request.fullName(), request.age(), request.classroom(), request.section());
        return toResponse(studentRepository.save(student));
    }

    @Transactional
    public StudentResponse update(Long id, StudentRequest request) {
        Student student = getEntity(id);
        student.update(request.fullName(), request.age(), request.classroom(), request.section());
        return toResponse(student);
    }

    @Transactional
    public void delete(Long id) {
        Student student = getEntity(id);
        student.deactivate();
    }

    public StudentResponse toResponse(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getFullName(),
                student.getAge(),
                student.getClassroom(),
                student.getSection(),
                student.isActive(),
                student.getCreatedAt()
        );
    }
}
