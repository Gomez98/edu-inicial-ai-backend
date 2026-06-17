package pe.edu.inicial.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import pe.edu.inicial.ai.domain.AreaCurricular;
import pe.edu.inicial.ai.domain.GradeLevel;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class StudentGradeDtos {
    public record StudentGradeRequest(
            @NotNull Long studentId,
            @NotNull Long competencyId,
            @NotBlank String period,
            @NotNull LocalDate evaluationDate,
            @NotNull GradeLevel grade,
            String teacherComment
    ) {}

    public record StudentGradeResponse(
            Long id,
            Long studentId,
            Long competencyId,
            AreaCurricular area,
            String competencyName,
            String period,
            LocalDate evaluationDate,
            GradeLevel grade,
            String teacherComment,
            LocalDateTime createdAt
    ) {}
}
