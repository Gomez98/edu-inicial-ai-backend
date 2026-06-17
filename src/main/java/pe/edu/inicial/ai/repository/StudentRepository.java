package pe.edu.inicial.ai.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.inicial.ai.domain.Student;

import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {

    // Punto 11: enlazar aulas con alumnos y ordenar por fecha
    List<Student> findByClassroom_IdOrderByCreatedAtAsc(Long classroomId);

    List<Student> findAllByOrderByCreatedAtAsc();

    List<Student> findByActiveTrueOrderByFullNameAsc();
}