package pe.edu.inicial.ai.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "heatmap_entries", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"evaluation_id", "student_id", "competency_id"})
})
public class HeatmapEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "evaluation_id")
    private BimestralEvaluation evaluation;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id")
    private Student student;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "competency_id")
    private Competency competency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private HeatmapLevel level;

    protected HeatmapEntry() {
    }

    public HeatmapEntry(BimestralEvaluation evaluation, Student student, Competency competency, HeatmapLevel level) {
        this.evaluation = evaluation;
        this.student = student;
        this.competency = competency;
        this.level = level;
    }

    public Long getId() { return id; }
    public BimestralEvaluation getEvaluation() { return evaluation; }
    public Student getStudent() { return student; }
    public Competency getCompetency() { return competency; }
    public HeatmapLevel getLevel() { return level; }

    public void setLevel(HeatmapLevel level) {
        this.level = level;
    }
}
