package pe.edu.inicial.ai.dto;

public record GenerateConclusionRequest(
        Long studentId,
        Long competencyId,
        String period
) {}