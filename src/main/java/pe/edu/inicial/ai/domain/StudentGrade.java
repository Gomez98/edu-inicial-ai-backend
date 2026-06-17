package pe.edu.inicial.ai.domain;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "student_grades")
public class StudentGrade {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Student student;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Competency competency;

    @Column(nullable = false)
    private String period;

    @Column(nullable = false)
    private LocalDate evaluationDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "grade_value", nullable = false)
    private GradeLevel grade;

    @Column(length = 4000)
    private String teacherComment;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected StudentGrade() {
    }

    public StudentGrade(Student student,
                        Competency competency,
                        String period,
                        LocalDate evaluationDate,
                        GradeLevel grade,
                        String teacherComment) {
        this.student = student;
        this.competency = competency;
        this.period = period;
        this.evaluationDate = evaluationDate;
        this.grade = grade;
        this.teacherComment = teacherComment;
    }

    public Long getId() { return id; }
    public Student getStudent() { return student; }
    public Competency getCompetency() { return competency; }
    public String getPeriod() { return period; }
    public LocalDate getEvaluationDate() { return evaluationDate; }
    public GradeLevel getGrade() { return grade; }
    public String getTeacherComment() { return teacherComment; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
