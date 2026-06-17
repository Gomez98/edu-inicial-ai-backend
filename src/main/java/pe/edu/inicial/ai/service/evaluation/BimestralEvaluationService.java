package pe.edu.inicial.ai.service.evaluation;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.inicial.ai.domain.*;
import pe.edu.inicial.ai.dto.BimestralEvaluationDtos.*;
import pe.edu.inicial.ai.repository.*;
import pe.edu.inicial.ai.service.NotFoundException;
import pe.edu.inicial.ai.service.StudentService;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class BimestralEvaluationService {

    private final BimestralEvaluationRepository evaluationRepository;
    private final HeatmapEntryRepository heatmapEntryRepository;
    private final EvaluationAnalysisRepository analysisRepository;
    private final ImprovementPlanRowRepository planRowRepository;
    private final CompetencyRepository competencyRepository;
    private final StudentService studentService;
    private final ClassroomRepository classroomRepository;

    public BimestralEvaluationService(
            BimestralEvaluationRepository evaluationRepository,
            HeatmapEntryRepository heatmapEntryRepository,
            EvaluationAnalysisRepository analysisRepository,
            ImprovementPlanRowRepository planRowRepository,
            CompetencyRepository competencyRepository,
            StudentService studentService,
            ClassroomRepository classroomRepository
    ) {
        this.evaluationRepository = evaluationRepository;
        this.heatmapEntryRepository = heatmapEntryRepository;
        this.analysisRepository = analysisRepository;
        this.planRowRepository = planRowRepository;
        this.competencyRepository = competencyRepository;
        this.studentService = studentService;
        this.classroomRepository = classroomRepository;
    }

    @Transactional(readOnly = true)
    public List<EvaluationResponse> list() {
        return evaluationRepository.findAllByOrderBySchoolYearDescCreatedAtDesc()
                .stream()
                .map(this::toEvaluationResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EvaluationResponse find(Long id) {
        return toEvaluationResponse(getEvaluation(id));
    }

    @Transactional
    public EvaluationResponse create(EvaluationRequest request) {
        Classroom classroom = classroomRepository.findById(request.classroomId())
                .orElseThrow(() -> new NotFoundException("Aula no encontrada: " + request.classroomId()));

        BimestralEvaluation evaluation = new BimestralEvaluation(
                request.schoolYear(),
                request.bimester(),
                classroom,
                request.title()
        );

        return toEvaluationResponse(evaluationRepository.save(evaluation));
    }

    @Transactional
    public EvaluationResponse update(Long id, EvaluationRequest request) {
        BimestralEvaluation evaluation = getEvaluation(id);

        Classroom classroom = classroomRepository.findById(request.classroomId())
                .orElseThrow(() -> new NotFoundException("Aula no encontrada: " + request.classroomId()));

        evaluation.update(
                request.schoolYear(),
                request.bimester(),
                classroom,
                request.title()
        );

        return toEvaluationResponse(evaluation);
    }

    @Transactional(readOnly = true)
    public List<HeatmapEntryResponse> getHeatmap(Long evaluationId) {
        getEvaluation(evaluationId);

        return heatmapEntryRepository
                .findByEvaluationIdOrderByStudentFullNameAscCompetencyAreaAscCompetencyNameAsc(evaluationId)
                .stream()
                .map(this::toHeatmapResponse)
                .toList();
    }

    @Transactional
    public List<HeatmapEntryResponse> saveHeatmap(Long evaluationId, HeatmapBulkRequest request) {
        BimestralEvaluation evaluation = getEvaluation(evaluationId);

        for (HeatmapEntryRequest item : request.entries()) {
            Student student = studentService.getEntity(item.studentId());

            Competency competency = competencyRepository.findById(item.competencyId())
                    .orElseThrow(() -> new NotFoundException("Competencia no encontrada: " + item.competencyId()));

            HeatmapEntry entry = heatmapEntryRepository
                    .findByEvaluationIdAndStudentIdAndCompetencyId(
                            evaluationId,
                            item.studentId(),
                            item.competencyId()
                    )
                    .orElseGet(() -> new HeatmapEntry(evaluation, student, competency, item.level()));

            entry.setLevel(item.level());
            heatmapEntryRepository.save(entry);
        }

        return getHeatmap(evaluationId);
    }

    @Transactional(readOnly = true)
    public ConsolidatedResponse getConsolidated(Long evaluationId) {
        BimestralEvaluation evaluation = getEvaluation(evaluationId);
        Classroom classroom = evaluation.getClassroom();

        if (classroom == null) {
            throw new IllegalStateException("La evaluación no tiene aula asociada.");
        }

        List<HeatmapEntry> entries = heatmapEntryRepository
                .findByEvaluationIdOrderByStudentFullNameAscCompetencyAreaAscCompetencyNameAsc(evaluationId);

        List<Student> students = studentService.listActiveEntities()
                .stream()
                .filter(student -> belongsToClassroom(student, classroom))
                .toList();
        int ageMonths = classroom.getAge() * 12;
        List<Competency> competencies = sortCompetencies(
                competencyRepository.findByMinAgeMonthsLessThanEqualAndMaxAgeMonthsGreaterThanEqualAndActiveTrue(
                        ageMonths,
                        ageMonths
                )
        );

        int totalStudents = students.size();

        Map<Long, List<HeatmapEntry>> byCompetency = entries.stream()
                .collect(Collectors.groupingBy(entry -> entry.getCompetency().getId()));

        List<ConsolidatedCompetencyResponse> competencyRows = competencies.stream()
                .map(competency -> buildCompetencyConsolidated(
                        competency,
                        totalStudents,
                        byCompetency.getOrDefault(competency.getId(), List.of())
                ))
                .sorted(Comparator
                        .comparingInt((ConsolidatedCompetencyResponse row) -> areaIndex(row.area()))
                        .thenComparing(ConsolidatedCompetencyResponse::competencyName))
                .toList();

        Map<AreaCurricular, List<ConsolidatedCompetencyResponse>> byArea = competencyRows.stream()
                .collect(Collectors.groupingBy(
                        ConsolidatedCompetencyResponse::area,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        List<ConsolidatedAreaResponse> areaRows = byArea.entrySet()
                .stream()
                .map(entry -> buildAreaConsolidated(entry.getKey(), entry.getValue()))
                .toList();

        return new ConsolidatedResponse(
                evaluation.getId(),
                evaluation.getTitle(),
                totalStudents,
                competencies.size(),
                entries.size(),
                competencyRows,
                areaRows
        );
    }

    @Transactional
    public List<AnalysisResponse> generateAnalysis(Long evaluationId) {
        BimestralEvaluation evaluation = getEvaluation(evaluationId);
        ConsolidatedResponse consolidated = getConsolidated(evaluationId);

        analysisRepository.deleteByEvaluationId(evaluationId);

        for (ConsolidatedCompetencyResponse row : consolidated.competencies()) {
            Competency competency = competencyRepository.findById(row.competencyId())
                    .orElseThrow(() -> new NotFoundException("Competencia no encontrada: " + row.competencyId()));

            EvaluationAnalysis analysis = new EvaluationAnalysis(
                    evaluation,
                    row.area(),
                    competency,
                    buildAchievedSummary(row),
                    buildDifficultySummary(row),
                    buildNeedsSummary(row),
                    buildRecommendation(row)
            );

            analysisRepository.save(analysis);
        }

        return getAnalysis(evaluationId);
    }

    @Transactional(readOnly = true)
    public List<AnalysisResponse> getAnalysis(Long evaluationId) {
        getEvaluation(evaluationId);

        return analysisRepository.findByEvaluationIdOrderByAreaAscCompetencyNameAsc(evaluationId)
                .stream()
                .sorted(Comparator
                        .comparingInt((EvaluationAnalysis analysis) -> areaIndex(analysis.getArea()))
                        .thenComparing(analysis -> {
                            Competency competency = analysis.getCompetency();
                            return competency != null && competency.getName() != null
                                    ? competency.getName()
                                    : "";
                        }))
                .map(this::toAnalysisResponse)
                .toList();
    }

    @Transactional
    public AnalysisResponse updateAnalysis(Long evaluationId, Long analysisId, AnalysisUpdateRequest request) {
        getEvaluation(evaluationId);

        EvaluationAnalysis analysis = analysisRepository.findById(analysisId)
                .orElseThrow(() -> new NotFoundException("Análisis no encontrado: " + analysisId));

        if (!Objects.equals(analysis.getEvaluation().getId(), evaluationId)) {
            throw new IllegalArgumentException("El análisis no pertenece a la evaluación indicada.");
        }

        analysis.update(
                request.achievedSummary(),
                request.difficultySummary(),
                request.needsSummary(),
                request.recommendation()
        );

        return toAnalysisResponse(analysis);
    }

    @Transactional
    public List<PlanRowResponse> generatePlan(Long evaluationId) {
        BimestralEvaluation evaluation = getEvaluation(evaluationId);
        ConsolidatedResponse consolidated = getConsolidated(evaluationId);

        planRowRepository.deleteByEvaluationId(evaluationId);

        for (ConsolidatedAreaResponse areaRow : consolidated.areas()) {
            if (
                    areaRow.avgInicioPercent() >= 30
                            || areaRow.avgProcesoPercent() >= 30
                            || areaRow.avgLogradoPercent() < 70
            ) {
                planRowRepository.save(buildPlanRow(evaluation, areaRow));
            }
        }

        if (planRowRepository.findByEvaluationIdOrderByAreaAscIdAsc(evaluationId).isEmpty()) {
            for (ConsolidatedAreaResponse areaRow : consolidated.areas()) {
                planRowRepository.save(buildPlanRow(evaluation, areaRow));
            }
        }

        return getPlan(evaluationId);
    }

    @Transactional(readOnly = true)
    public List<PlanRowResponse> getPlan(Long evaluationId) {
        getEvaluation(evaluationId);

        return planRowRepository.findByEvaluationIdOrderByAreaAscIdAsc(evaluationId)
                .stream()
                .sorted(Comparator
                        .comparingInt((ImprovementPlanRow row) -> areaIndex(row.getArea()))
                        .thenComparing(ImprovementPlanRow::getId))
                .map(this::toPlanResponse)
                .toList();
    }

    @Transactional
    public PlanRowResponse updatePlanRow(Long evaluationId, Long rowId, PlanRowUpdateRequest request) {
        getEvaluation(evaluationId);

        ImprovementPlanRow row = planRowRepository.findById(rowId)
                .orElseThrow(() -> new NotFoundException("Fila del plan no encontrada: " + rowId));

        if (!Objects.equals(row.getEvaluation().getId(), evaluationId)) {
            throw new IllegalArgumentException("La fila del plan no pertenece a la evaluación indicada.");
        }

        row.update(
                request.problem(),
                request.goal(),
                request.improvementAction(),
                request.activities(),
                request.correctiveActions(),
                request.responsible(),
                request.schedule(),
                request.evidence()
        );

        return toPlanResponse(row);
    }

    @Transactional(readOnly = true)
    public BimestralEvaluation getEvaluation(Long id) {
        return evaluationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Evaluación bimestral no encontrada: " + id));
    }

    private ConsolidatedCompetencyResponse buildCompetencyConsolidated(
            Competency competency,
            int totalStudents,
            List<HeatmapEntry> entries
    ) {
        int logrado = count(entries, HeatmapLevel.LOGRADO);
        int proceso = count(entries, HeatmapLevel.PROCESO);
        int inicio = count(entries, HeatmapLevel.INICIO);
        int noEvaluado = Math.max(0, totalStudents - logrado - proceso - inicio);

        AreaCurricular area = competency.getAreaEnum();

        return new ConsolidatedCompetencyResponse(
                competency.getId(),
                area,
                areaLabel(area),
                areaColor(area),
                competency.getName(),
                totalStudents,
                logrado,
                percent(logrado, totalStudents),
                proceso,
                percent(proceso, totalStudents),
                inicio,
                percent(inicio, totalStudents),
                noEvaluado,
                percent(noEvaluado, totalStudents)
        );
    }

    private ConsolidatedAreaResponse buildAreaConsolidated(
            AreaCurricular area,
            List<ConsolidatedCompetencyResponse> rows
    ) {
        int size = rows.isEmpty() ? 1 : rows.size();

        return new ConsolidatedAreaResponse(
                area,
                areaLabel(area),
                areaColor(area),
                rows.size(),
                round(rows.stream().mapToDouble(ConsolidatedCompetencyResponse::logradoPercent).sum() / size),
                round(rows.stream().mapToDouble(ConsolidatedCompetencyResponse::procesoPercent).sum() / size),
                round(rows.stream().mapToDouble(ConsolidatedCompetencyResponse::inicioPercent).sum() / size),
                round(rows.stream().mapToDouble(ConsolidatedCompetencyResponse::noEvaluadoPercent).sum() / size)
        );
    }

    private int count(List<HeatmapEntry> entries, HeatmapLevel level) {
        return (int) entries.stream()
                .filter(entry -> entry.getLevel() == level)
                .count();
    }

    private double percent(int count, int total) {
        if (total <= 0) {
            return 0.0;
        }

        return round((count * 100.0) / total);
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private String buildAchievedSummary(ConsolidatedCompetencyResponse row) {
        return "En la competencia \"" + row.competencyName() + "\" se observa "
                + row.logradoPercent() + "% en logrado y "
                + row.procesoPercent() + "% en proceso.";
    }

    private String buildDifficultySummary(ConsolidatedCompetencyResponse row) {
        if (row.inicioPercent() >= 60) {
            return "La principal dificultad se ubica en el nivel inicio, con "
                    + row.inicioPercent()
                    + "% de estudiantes que requieren acompañamiento sostenido.";
        }

        if (row.procesoPercent() >= 40) {
            return "Un grupo importante se encuentra en proceso, por lo que necesita experiencias continuas para consolidar la competencia.";
        }

        return "Las dificultades identificadas son focalizadas y deben atenderse con seguimiento individual y actividades de refuerzo.";
    }

    private String buildNeedsSummary(ConsolidatedCompetencyResponse row) {
        return switch (row.area()) {
            case PERSONAL_SOCIAL ->
                    "Fortalecer la autonomía, la expresión de emociones, la convivencia y el cumplimiento de acuerdos sencillos.";

            case PSICOMOTRICIDAD ->
                    "Reforzar el control corporal, equilibrio, coordinación y seguridad en desplazamientos y juegos motrices.";

            case COMUNICACION ->
                    "Promover la expresión oral, la escucha activa, la comprensión de textos y la participación en situaciones comunicativas.";

            case MATEMATICA ->
                    "Desarrollar experiencias de agrupación, comparación, conteo, ubicación espacial y resolución de problemas cotidianos.";

            case CIENCIA_TECNOLOGIA ->
                    "Favorecer la curiosidad, observación, formulación de preguntas, exploración y comunicación de descubrimientos.";

            case ENTORNOS_VIRTUALES_TIC ->
                    "Promover el uso acompañado, seguro y pertinente de recursos digitales, favoreciendo la exploración, comunicación y representación de ideas mediante entornos virtuales.";

            case APRENDIZAJE_AUTONOMO ->
                    "Fortalecer la iniciativa, la perseverancia, la organización de acciones sencillas y la identificación de avances o dificultades durante las actividades de aprendizaje.";

            case CASTELLANO_SEGUNDA_LENGUA ->
                    "Reforzar la comprensión y expresión oral en castellano como segunda lengua mediante situaciones comunicativas cercanas y significativas.";

            case DESCUBRIMIENTO_MUNDO ->
                    "Favorecer la exploración del entorno, la observación, la formulación de preguntas y la comunicación de descubrimientos sobre el mundo que lo rodea.";
        };
    }

    private String buildRecommendation(ConsolidatedCompetencyResponse row) {
        return "Implementar actividades lúdicas, uso de material concreto, acompañamiento afectivo y participación de las familias para incrementar progresivamente el nivel de logro.";
    }

    private ImprovementPlanRow buildPlanRow(BimestralEvaluation evaluation, ConsolidatedAreaResponse row) {
        String areaName = areaLabel(row.area());

        String problem = "El área de " + areaName + " presenta "
                + row.avgInicioPercent()
                + "% promedio en inicio y "
                + row.avgProcesoPercent()
                + "% promedio en proceso.";

        String goal = "Incrementar el porcentaje de estudiantes en nivel logrado y reducir los niveles de inicio durante el siguiente bimestre.";

        String action = "Aplicación de estrategias didácticas priorizadas según las competencias con menor nivel de logro.";

        String activities = switch (row.area()) {
            case PERSONAL_SOCIAL ->
                    "Juegos de integración, acuerdos de aula, reconocimiento de emociones, responsabilidades sencillas y diálogo con familias.";

            case PSICOMOTRICIDAD ->
                    "Circuitos motores, juegos de equilibrio, desplazamientos, coordinación gruesa y actividades de movimiento libre supervisado.";

            case COMUNICACION ->
                    "Lectura de cuentos, asambleas, dramatizaciones, canciones, lectura de imágenes y expresión oral diaria.";

            case MATEMATICA ->
                    "Juegos de clasificación, conteo, seriación, ubicación espacial, comparación de cantidades y resolución de situaciones cotidianas.";

            case CIENCIA_TECNOLOGIA ->
                    "Exploración de objetos, experimentos sencillos, observación de seres vivos, formulación de preguntas y registro gráfico de hallazgos.";

            case ENTORNOS_VIRTUALES_TIC ->
                    "Uso acompañado de recursos digitales, exploración de imágenes, audios o videos educativos, registro de experiencias con apoyo docente y conversación sobre el uso seguro de la tecnología.";

            case APRENDIZAJE_AUTONOMO ->
                    "Actividades donde los niños elijan materiales, expresen qué desean lograr, intenten resolver dificultades, comenten cómo realizaron la actividad y reconozcan sus avances con apoyo de la docente.";

            case CASTELLANO_SEGUNDA_LENGUA ->
                    "Juegos verbales, canciones, conversaciones guiadas, uso de imágenes, cuentos breves y situaciones cotidianas para fortalecer la comprensión y expresión oral en castellano.";

            case DESCUBRIMIENTO_MUNDO ->
                    "Exploración del entorno, observación de objetos y seres vivos, formulación de preguntas, experimentos sencillos y registro gráfico de hallazgos.";
        };

        return new ImprovementPlanRow(
                evaluation,
                row.area(),
                problem,
                goal,
                action,
                activities,
                "Trabajo colegiado, seguimiento de evidencias y ajustes de las experiencias de aprendizaje.",
                "Docente, auxiliares y padres de familia",
                "Durante el siguiente bimestre",
                "Mapa de calor, consolidado, fotografías, anecdotario y producciones de los estudiantes"
        );
    }

    private EvaluationResponse toEvaluationResponse(BimestralEvaluation evaluation) {
        Classroom classroom = evaluation.getClassroom();

        return new EvaluationResponse(
                evaluation.getId(),
                evaluation.getTitle(),
                evaluation.getSchoolYear(),
                evaluation.getBimester(),

                classroom != null ? classroom.getId() : null,
                classroom != null ? classroom.getName() : "",
                classroom != null ? classroom.getAge() : null,
                classroom != null ? classroom.getSection() : "",
                classroom != null ? classroom.getDirectorName() : "",
                classroom != null ? classroom.getTeacherName() : "",
                classroom != null ? classroom.getShift() : "",
                classroom != null ? classroom.getCycle() : null,

                evaluation.getCreatedAt()
        );
    }

    private HeatmapEntryResponse toHeatmapResponse(HeatmapEntry entry) {
        AreaCurricular area = entry.getCompetency().getAreaEnum();
        return new HeatmapEntryResponse(
                entry.getId(),
                entry.getStudent().getId(),
                entry.getStudent().getFullName(),
                entry.getCompetency().getId(),
                area,
                areaLabel(area),
                areaColor(area),
                entry.getCompetency().getName(),
                entry.getLevel()
        );
    }

    private AnalysisResponse toAnalysisResponse(EvaluationAnalysis analysis) {
        AreaCurricular area = analysis.getArea();
        Competency competency = analysis.getCompetency();

        return new AnalysisResponse(
                analysis.getId(),
                area,
                areaLabel(area),
                areaColor(area),
                competency != null ? competency.getId() : null,
                competency != null ? competency.getName() : null,
                analysis.getAchievedSummary(),
                analysis.getDifficultySummary(),
                analysis.getNeedsSummary(),
                analysis.getRecommendation()
        );
    }

    private PlanRowResponse toPlanResponse(ImprovementPlanRow row) {
        AreaCurricular area = row.getArea();

        return new PlanRowResponse(
                row.getId(),
                area,
                areaLabel(area),
                areaColor(area),
                row.getProblem(),
                row.getGoal(),
                row.getImprovementAction(),
                row.getActivities(),
                row.getCorrectiveActions(),
                row.getResponsible(),
                row.getSchedule(),
                row.getEvidence()
        );
    }

    private boolean belongsToClassroom(Student student, Classroom classroom) {
        if (student == null || classroom == null || student.getClassroom() == null) {
            return false;
        }

        return Objects.equals(student.getClassroom().getId(), classroom.getId());
    }

    private List<Competency> sortCompetencies(List<Competency> competencies) {
        return competencies.stream()
                .sorted(Comparator
                        .comparingInt((Competency competency) -> areaIndex(competency.getAreaEnum()))
                        .thenComparing(Competency::getName))
                .toList();
    }

    private int areaIndex(AreaCurricular area) {
        return area != null ? area.getOrder() : Integer.MAX_VALUE;
    }

    private String areaLabel(AreaCurricular area) {
        return area != null ? area.getLabel() : "";
    }

    private String areaColor(AreaCurricular area) {
        return area != null ? area.getColor() : "";
    }
}