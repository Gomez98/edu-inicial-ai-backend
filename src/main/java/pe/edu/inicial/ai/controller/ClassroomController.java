package pe.edu.inicial.ai.controller;

import org.springframework.web.bind.annotation.*;
import pe.edu.inicial.ai.domain.Classroom;
import pe.edu.inicial.ai.repository.ClassroomRepository;

import java.util.List;

@RestController
@RequestMapping("/api/classrooms")
public class ClassroomController {

    private final ClassroomRepository repository;

    public ClassroomController(ClassroomRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Classroom> list() {
        return repository.findAll();
    }

    @PostMapping
    public Classroom create(@RequestBody Classroom classroom) {
        return repository.save(classroom);
    }

    @PutMapping("/{id}")
    public Classroom update(@PathVariable Long id, @RequestBody Classroom request) {
        Classroom classroom = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Aula no encontrada"));

        classroom.setName(request.getName());
        classroom.setAge(request.getAge());
        classroom.setSection(request.getSection());
        classroom.setStudentCount(request.getStudentCount());
        classroom.setDirectorName(request.getDirectorName());
        classroom.setTeacherName(request.getTeacherName());
        classroom.setShift(request.getShift());

        return repository.save(classroom);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        repository.deleteById(id);
    }
}