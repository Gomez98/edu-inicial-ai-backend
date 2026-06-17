package pe.edu.inicial.ai.domain;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "observations")
public class Observation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    private Competency competency;

    @Column(nullable = false)
    private LocalDate observationDate;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 4000)
    private String note;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PerformanceLevel level;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected Observation() {
    }

    public Observation(Student student, Competency competency, LocalDate observationDate, String title, String note, PerformanceLevel level) {
        this.student = student;
        this.competency = competency;
        this.observationDate = observationDate;
        this.title = title;
        this.note = note;
        this.level = level;
    }

    public Long getId() { return id; }
    public Student getStudent() { return student; }
    public Competency getCompetency() { return competency; }
    public LocalDate getObservationDate() { return observationDate; }
    public String getTitle() { return title; }
    public String getNote() { return note; }
    public PerformanceLevel getLevel() { return level; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
