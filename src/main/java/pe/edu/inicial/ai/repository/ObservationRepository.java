package pe.edu.inicial.ai.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.inicial.ai.domain.Observation;

import java.util.List;

public interface ObservationRepository extends JpaRepository<Observation, Long> {
    List<Observation> findByStudentIdOrderByObservationDateDescCreatedAtDesc(Long studentId);

    List<Observation> findByStudentId(Long studentId);

}
