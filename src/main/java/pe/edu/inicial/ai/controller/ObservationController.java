package pe.edu.inicial.ai.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.inicial.ai.dto.ObservationDtos.ObservationRequest;
import pe.edu.inicial.ai.dto.ObservationDtos.ObservationResponse;
import pe.edu.inicial.ai.service.ObservationService;

import java.util.List;

@RestController
@RequestMapping("/api/observations")
public class ObservationController {
    private final ObservationService observationService;

    public ObservationController(ObservationService observationService) {
        this.observationService = observationService;
    }

    @GetMapping
    public List<ObservationResponse> listByStudent(@RequestParam Long studentId) {
        return observationService.listByStudent(studentId);
    }

    @PostMapping
    public ResponseEntity<ObservationResponse> create(@Valid @RequestBody ObservationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(observationService.create(request));
    }
}
