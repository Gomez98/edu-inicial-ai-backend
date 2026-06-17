package pe.edu.inicial.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import pe.edu.inicial.ai.domain.DeliverableType;

import java.time.LocalDateTime;

public class DeliverableDtos {
    public record GenerateDeliverableRequest(
            @NotNull Long studentId,
            @NotNull DeliverableType type,
            @NotBlank String period,
            String additionalNotes
    ) {}

    public record DeliverableResponse(
            Long id,
            Long studentId,
            String studentName,
            DeliverableType type,
            String period,
            String generatedText,
            String recommendations,
            LocalDateTime createdAt
    ) {}
}
