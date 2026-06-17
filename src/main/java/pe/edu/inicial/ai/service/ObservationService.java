package pe.edu.inicial.ai.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.inicial.ai.domain.Competency;
import pe.edu.inicial.ai.domain.Observation;
import pe.edu.inicial.ai.dto.ObservationDtos.ObservationRequest;
import pe.edu.inicial.ai.dto.ObservationDtos.ObservationResponse;
import pe.edu.inicial.ai.repository.CompetencyRepository;
import pe.edu.inicial.ai.repository.ObservationRepository;

import java.util.List;

@Service
public class ObservationService {
    private final ObservationRepository observationRepository;
    private final CompetencyRepository competencyRepository;
    private final StudentService studentService;

    public ObservationService(ObservationRepository observationRepository,
                              CompetencyRepository competencyRepository,
                              StudentService studentService) {
        this.observationRepository = observationRepository;
        this.competencyRepository = competencyRepository;
        this.studentService = studentService;
    }

    @Transactional(readOnly = true)
    public List<ObservationResponse> listByStudent(Long studentId) {
        return observationRepository.findByStudentIdOrderByObservationDateDescCreatedAtDesc(studentId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ObservationResponse create(ObservationRequest request) {
        var student = studentService.getEntity(request.studentId());
        Competency competency = null;
        if (request.competencyId() != null) {
            competency = competencyRepository.findById(request.competencyId())
                    .orElseThrow(() -> new NotFoundException("Competencia no encontrada: " + request.competencyId()));
        }
        Observation observation = new Observation(
                student,
                competency,
                request.observationDate(),
                request.title(),
                request.note(),
                request.level()
        );
        return toResponse(observationRepository.save(observation));
    }

    private ObservationResponse toResponse(Observation observation) {
        Competency competency = observation.getCompetency();
        return new ObservationResponse(
                observation.getId(),
                observation.getStudent().getId(),
                competency == null ? null : competency.getId(),
                competency == null ? null : competency.getArea(),
                competency == null ? null : competency.getName(),
                observation.getObservationDate(),
                observation.getTitle(),
                observation.getNote(),
                observation.getLevel(),
                observation.getCreatedAt()
        );
    }
}
