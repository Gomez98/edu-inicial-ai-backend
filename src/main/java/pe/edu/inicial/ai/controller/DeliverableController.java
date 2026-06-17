package pe.edu.inicial.ai.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.inicial.ai.dto.DeliverableDtos.DeliverableResponse;
import pe.edu.inicial.ai.dto.DeliverableDtos.GenerateDeliverableRequest;
import pe.edu.inicial.ai.service.DeliverableService;

import java.util.List;

@RestController
@RequestMapping("/api/deliverables")
public class DeliverableController {
    private final DeliverableService deliverableService;

    public DeliverableController(DeliverableService deliverableService) {
        this.deliverableService = deliverableService;
    }

    @GetMapping
    public List<DeliverableResponse> listByStudent(@RequestParam Long studentId) {
        return deliverableService.listByStudent(studentId);
    }

    @PostMapping("/generate")
    public ResponseEntity<DeliverableResponse> generate(@Valid @RequestBody GenerateDeliverableRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(deliverableService.generate(request));
    }
}
