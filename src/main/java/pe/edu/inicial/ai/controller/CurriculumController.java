package pe.edu.inicial.ai.controller;

import org.springframework.web.bind.annotation.*;
import pe.edu.inicial.ai.dto.CurriculumDtos.CompetencyResponse;
import pe.edu.inicial.ai.service.CurriculumService;

import java.util.List;

@RestController
@RequestMapping("/api/curriculum")
public class CurriculumController {
    private final CurriculumService curriculumService;

    public CurriculumController(CurriculumService curriculumService) {
        this.curriculumService = curriculumService;
    }

    @GetMapping("/competencies")
    public List<CompetencyResponse> listCompetencies(@RequestParam(defaultValue = "3") Integer age) {
        return curriculumService.listCompetencies(age);
    }
}
