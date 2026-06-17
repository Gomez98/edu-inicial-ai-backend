package pe.edu.inicial.ai.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "classroom")
public class Classroom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nombre del aula.
     * Ejemplo: Policías, Conejitos, Aula Amarilla.
     */
    @Column(nullable = false, length = 120)
    private String name;

    /**
     * Edad del aula: 3, 4 o 5 años.
     */
    @Column(nullable = false)
    private Integer age;

    /**
     * Sección: A, B, C, etc.
     */
    @Column(nullable = false, length = 50)
    private String section;

    @Column(name = "student_count")
    private Integer studentCount;

    @Column(name = "director_name", length = 150)
    private String directorName;

    @Column(name = "teacher_name", length = 150)
    private String teacherName;

    @Column(length = 50)
    private String shift;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EducationCycle cycle;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected Classroom() {
    }

    public Classroom(
            String name,
            Integer age,
            String section,
            Integer studentCount,
            String directorName,
            String teacherName,
            String shift
    ) {
        this.name = name;
        this.age = age;
        this.section = section;
        this.studentCount = studentCount;
        this.directorName = directorName;
        this.teacherName = teacherName;
        this.shift = shift;
        this.cycle = EducationCycle.fromAge(age);
    }

    @PrePersist
    @PreUpdate
    public void assignCycle() {
        this.cycle = EducationCycle.fromAge(this.age);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Integer getAge() {
        return age;
    }

    public String getSection() {
        return section;
    }

    public Integer getStudentCount() {
        return studentCount;
    }

    public String getDirectorName() {
        return directorName;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public String getShift() {
        return shift;
    }

    public EducationCycle getCycle() {
        return cycle;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAge(Integer age) {
        this.age = age;
        this.cycle = EducationCycle.fromAge(age);
    }

    public void setSection(String section) {
        this.section = section;
    }

    public void setStudentCount(Integer studentCount) {
        this.studentCount = studentCount;
    }

    public void setDirectorName(String directorName) {
        this.directorName = directorName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public void setShift(String shift) {
        this.shift = shift;
    }

}