package pe.edu.inicial.ai.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.inicial.ai.domain.Deliverable;
import pe.edu.inicial.ai.dto.DeliverableDtos.DeliverableResponse;
import pe.edu.inicial.ai.dto.DeliverableDtos.GenerateDeliverableRequest;
import pe.edu.inicial.ai.repository.DeliverableRepository;
import pe.edu.inicial.ai.repository.ObservationRepository;
import pe.edu.inicial.ai.repository.StudentGradeRepository;
import pe.edu.inicial.ai.service.ai.AiProvider;

import java.util.List;

@Service
public class DeliverableService {
    private final DeliverableRepository deliverableRepository;
    private final ObservationRepository observationRepository;
    private final StudentGradeRepository studentGradeRepository;
    private final StudentService studentService;
    private final AiProvider aiProvider;

    public DeliverableService(DeliverableRepository deliverableRepository,
                              ObservationRepository observationRepository,
                              StudentGradeRepository studentGradeRepository,
                              StudentService studentService,
                              AiProvider aiProvider) {
        this.deliverableRepository = deliverableRepository;
        this.observationRepository = observationRepository;
        this.studentGradeRepository = studentGradeRepository;
        this.studentService = studentService;
        this.aiProvider = aiProvider;
    }

    @Transactional(readOnly = true)
    public List<DeliverableResponse> listByStudent(Long studentId) {
        return deliverableRepository.findByStudentIdOrderByCreatedAtDesc(studentId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public DeliverableResponse generate(GenerateDeliverableRequest request) {
        var student = studentService.getEntity(request.studentId());
        var observations = observationRepository.findByStudentIdOrderByObservationDateDescCreatedAtDesc(request.studentId());
        var grades = studentGradeRepository.findByStudentIdOrderByEvaluationDateDescCreatedAtDesc(request.studentId());
        var draft = aiProvider.generate(new AiProvider.DraftContext(
                student,
                request.type().name(),
                request.period(),
                request.additionalNotes(),
                observations,
                grades
        ));

        var deliverable = new Deliverable(student, request.type(), request.period(), draft.generatedText(), draft.recommendations());
        return toResponse(deliverableRepository.save(deliverable));
    }

    private DeliverableResponse toResponse(Deliverable deliverable) {
        return new DeliverableResponse(
                deliverable.getId(),
                deliverable.getStudent().getId(),
                deliverable.getStudent().getFullName(),
                deliverable.getType(),
                deliverable.getPeriod(),
                deliverable.getGeneratedText(),
                deliverable.getRecommendations(),
                deliverable.getCreatedAt()
        );
    }
}
