package pe.edu.inicial.ai.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "bimestral_evaluation")
public class BimestralEvaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_year", nullable = false)
    private Integer schoolYear;

    @Enumerated(EnumType.STRING)
    @Column(name = "bimester", nullable = false, length = 30)
    private Bimester bimester;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "classroom_id", nullable = false)
    private Classroom classroom;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected BimestralEvaluation() {
    }

    public BimestralEvaluation(
            Integer schoolYear,
            Bimester bimester,
            Classroom classroom,
            String title
    ) {
        this.schoolYear = schoolYear;
        this.bimester = bimester;
        this.classroom = classroom;
        this.title = title;
    }

    public void update(
            Integer schoolYear,
            Bimester bimester,
            Classroom classroom,
            String title
    ) {
        this.schoolYear = schoolYear;
        this.bimester = bimester;
        this.classroom = classroom;
        this.title = title;
    }

    public Long getId() {
        return id;
    }

    public Integer getSchoolYear() {
        return schoolYear;
    }

    public Bimester getBimester() {
        return bimester;
    }

    public Classroom getClassroom() {
        return classroom;
    }

    public String getTitle() {
        return title;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Integer getAge() {
        return classroom != null ? classroom.getAge() : null;
    }

    public String getClassroomName() {
        return classroom != null ? classroom.getName() : "";
    }

    public String getSection() {
        return classroom != null ? classroom.getSection() : "";
    }

    public String getTeacherName() {
        return classroom != null ? classroom.getTeacherName() : "";
    }

    public String getDirectorName() {
        return classroom != null ? classroom.getDirectorName() : "";
    }

    public String getShift() {
        return classroom != null ? classroom.getShift() : "";
    }

    public EducationCycle getCycle() {
        return classroom != null ? classroom.getCycle() : null;
    }

    public void setSchoolYear(Integer schoolYear) {
        this.schoolYear = schoolYear;
    }

    public void setBimester(Bimester bimester) {
        this.bimester = bimester;
    }

    public void setClassroom(Classroom classroom) {
        this.classroom = classroom;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}