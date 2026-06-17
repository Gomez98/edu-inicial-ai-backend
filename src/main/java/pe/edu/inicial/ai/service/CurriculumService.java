package pe.edu.inicial.ai.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.inicial.ai.dto.CurriculumDtos.CompetencyResponse;
import pe.edu.inicial.ai.repository.CompetencyRepository;

import java.util.List;

@Service
public class CurriculumService {
    private final CompetencyRepository competencyRepository;

    public CurriculumService(CompetencyRepository competencyRepository) {
        this.competencyRepository = competencyRepository;
    }

    @Transactional(readOnly = true)
    public List<CompetencyResponse> listCompetencies(Integer age) {
        return competencyRepository.findByAgeOrderByAreaAscNameAsc(age).stream()
                .map(c -> new CompetencyResponse(c.getId(), c.getArea(), c.getName(), c.getDescription(), c.getAge()))
                .toList();
    }
}
