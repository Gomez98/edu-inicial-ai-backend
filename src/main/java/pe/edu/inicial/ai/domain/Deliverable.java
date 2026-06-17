package pe.edu.inicial.ai.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "deliverables")
public class Deliverable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Student student;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeliverableType type;

    @Column(nullable = false)
    private String period;

    @Column(nullable = false, length = 8000)
    private String generatedText;

    @Column(length = 2000)
    private String recommendations;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected Deliverable() {
    }

    public Deliverable(Student student, DeliverableType type, String period, String generatedText, String recommendations) {
        this.student = student;
        this.type = type;
        this.period = period;
        this.generatedText = generatedText;
        this.recommendations = recommendations;
    }

    public Long getId() { return id; }
    public Student getStudent() { return student; }
    public DeliverableType getType() { return type; }
    public String getPeriod() { return period; }
    public String getGeneratedText() { return generatedText; }
    public String getRecommendations() { return recommendations; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
