package pe.edu.inicial.ai.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import pe.edu.inicial.ai.domain.AreaCurricular;
import pe.edu.inicial.ai.domain.Bimester;
import pe.edu.inicial.ai.domain.EducationCycle;
import pe.edu.inicial.ai.domain.HeatmapLevel;

import java.time.LocalDateTime;
import java.util.List;

public class BimestralEvaluationDtos {

    public record EvaluationRequest(
            @NotNull @Min(2020) @Max(2100) Integer schoolYear,
            @NotNull Bimester bimester,
            @NotNull Long classroomId,
            @NotBlank String title
    ) {
    }

    public record EvaluationResponse(
            Long id,
            String title,
            Integer schoolYear,
            Bimester bimester,

            Long classroomId,
            String classroom,
            Integer age,
            String section,
            String directorName,
            String teacherName,
            String shift,
            EducationCycle cycle,

            LocalDateTime createdAt
    ) {
    }

    public record HeatmapEntryRequest(
            @NotNull Long studentId,
            @NotNull Long competencyId,
            @NotNull HeatmapLevel level
    ) {
    }

    public record HeatmapBulkRequest(
            @Valid @NotEmpty List<HeatmapEntryRequest> entries
    ) {
    }

    public record HeatmapEntryResponse(
            Long id,
            Long studentId,
            String studentName,
            Long competencyId,
            AreaCurricular area,
            String areaLabel,
            String areaColor,
            String competencyName,
            HeatmapLevel level
    ) {
    }

    public record ConsolidatedCompetencyResponse(
            Long competencyId,
            AreaCurricular area,
            String areaLabel,
            String areaColor,
            String competencyName,
            int totalStudents,
            int logradoCount,
            double logradoPercent,
            int procesoCount,
            double procesoPercent,
            int inicioCount,
            double inicioPercent,
            int noEvaluadoCount,
            double noEvaluadoPercent
    ) {
    }

    public record ConsolidatedAreaResponse(
            AreaCurricular area,
            String areaLabel,
            String areaColor,
            int competencyCount,
            double avgLogradoPercent,
            double avgProcesoPercent,
            double avgInicioPercent,
            double avgNoEvaluadoPercent
    ) {
    }

    public record ConsolidatedResponse(
            Long evaluationId,
            String title,
            int totalStudents,
            int totalCompetencies,
            int totalEntries,
            List<ConsolidatedCompetencyResponse> competencies,
            List<ConsolidatedAreaResponse> areas
    ) {
    }

    public record AnalysisResponse(
            Long id,
            AreaCurricular area,
            String areaLabel,
            String areaColor,
            Long competencyId,
            String competencyName,
            String achievedSummary,
            String difficultySummary,
            String needsSummary,
            String recommendation
    ) {
    }

    public record AnalysisUpdateRequest(
            @NotBlank String achievedSummary,
            @NotBlank String difficultySummary,
            @NotBlank String needsSummary,
            @NotBlank String recommendation
    ) {
    }

    public record PlanRowResponse(
            Long id,
            AreaCurricular area,
            String areaLabel,
            String areaColor,
            String problem,
            String goal,
            String improvementAction,
            String activities,
            String correctiveActions,
            String responsible,
            String schedule,
            String evidence
    ) {
    }

    public record PlanRowUpdateRequest(
            @NotBlank String problem,
            @NotBlank String goal,
            @NotBlank String improvementAction,
            @NotBlank String activities,
            String correctiveActions,
            @NotBlank String responsible,
            String schedule,
            String evidence
    ) {
    }
}