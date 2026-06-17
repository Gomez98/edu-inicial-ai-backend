package pe.edu.inicial.ai.domain;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "student")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(name = "age_months")
    private Integer ageMonths;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "classroom_id")
    private Classroom classroom;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected Student() {
    }

    public Student(String fullName, Integer ageMonths, Classroom classroom) {
        this.fullName = fullName;
        this.ageMonths = ageMonths;
        this.classroom = classroom;
    }

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public Integer getAgeMonths() { return ageMonths; }
    public Classroom getClassroom() { return classroom; }
    public Instant getCreatedAt() { return createdAt; }

    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setAgeMonths(Integer ageMonths) { this.ageMonths = ageMonths; }
    public void setClassroom(Classroom classroom) { this.classroom = classroom; }
}