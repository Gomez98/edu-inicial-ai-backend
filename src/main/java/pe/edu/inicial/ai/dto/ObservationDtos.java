package pe.edu.inicial.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import pe.edu.inicial.ai.domain.AreaCurricular;
import pe.edu.inicial.ai.domain.PerformanceLevel;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ObservationDtos {
    public record ObservationRequest(
            @NotNull Long studentId,
            Long competencyId,
            @NotNull LocalDate observationDate,
            @NotBlank String title,
            @NotBlank String note,
            @NotNull PerformanceLevel level
    ) {}

    public record ObservationResponse(
            Long id,
            Long studentId,
            Long competencyId,
            AreaCurricular area,
            String competencyName,
            LocalDate observationDate,
            String title,
            String note,
            PerformanceLevel level,
            LocalDateTime createdAt
    ) {}
}
