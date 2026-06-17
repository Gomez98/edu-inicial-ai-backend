package pe.edu.inicial.ai.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

public class StudentDtos {
    public record StudentRequest(
            @NotBlank String fullName,
            @Min(3) @Max(5) Integer age,
            @NotBlank String classroom,
            @NotBlank String section
    ) {}

    public record StudentResponse(
            Long id,
            String fullName,
            Integer age,
            String classroom,
            String section,
            boolean active,
            LocalDateTime createdAt
    ) {}
}
