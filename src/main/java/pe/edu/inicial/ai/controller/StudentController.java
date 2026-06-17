package pe.edu.inicial.ai.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import pe.edu.inicial.ai.dto.StudentDtos.StudentRequest;
import pe.edu.inicial.ai.dto.StudentDtos.StudentResponse;
import pe.edu.inicial.ai.dto.StudentImportDtos;
import pe.edu.inicial.ai.service.StudentExcelImportService;
import pe.edu.inicial.ai.service.StudentService;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {
    private final StudentService studentService;
    private final StudentExcelImportService studentExcelImportService;

    public StudentController(StudentService studentService, StudentExcelImportService studentExcelImportService) {
        this.studentService = studentService;
        this.studentExcelImportService = studentExcelImportService;
    }

    @GetMapping
    public List<StudentResponse> list() {
        return studentService.list();
    }

    @GetMapping("/{id}")
    public StudentResponse find(@PathVariable Long id) {
        return studentService.find(id);
    }

    @PostMapping
    public ResponseEntity<StudentResponse> create(@Valid @RequestBody StudentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.create(request));
    }

    @PutMapping("/{id}")
    public StudentResponse update(@PathVariable Long id, @Valid @RequestBody StudentRequest request) {
        return studentService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        studentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/import-excel", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public StudentImportDtos.StudentImportResponse importExcel(
            @RequestParam("file") MultipartFile file,
            @RequestParam("age") Integer age,
            @RequestParam("classroom") String classroom,
            @RequestParam("section") String section
    ) {
        return studentExcelImportService.importStudents(file, age, classroom, section);
    }
}
