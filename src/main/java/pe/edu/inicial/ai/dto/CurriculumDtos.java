package pe.edu.inicial.ai.dto;

import pe.edu.inicial.ai.domain.AreaCurricular;

public class CurriculumDtos {
    public record CompetencyResponse(Long id, AreaCurricular area, String name, String description, Integer age) {}
}
