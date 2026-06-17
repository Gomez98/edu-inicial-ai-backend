package pe.edu.inicial.ai.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.inicial.ai.dto.StudentGradeDtos.StudentGradeRequest;
import pe.edu.inicial.ai.dto.StudentGradeDtos.StudentGradeResponse;
import pe.edu.inicial.ai.service.StudentGradeService;

import java.util.List;

@RestController
@RequestMapping("/api/grades")
public class StudentGradeController {
    private final StudentGradeService studentGradeService;

    public StudentGradeController(StudentGradeService studentGradeService) {
        this.studentGradeService = studentGradeService;
    }

    @GetMapping
    public List<StudentGradeResponse> listByStudent(@RequestParam Long studentId) {
        return studentGradeService.listByStudent(studentId);
    }

    @PostMapping
    public ResponseEntity<StudentGradeResponse> create(@Valid @RequestBody StudentGradeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentGradeService.create(request));
    }
}
