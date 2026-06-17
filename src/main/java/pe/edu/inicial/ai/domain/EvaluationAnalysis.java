package pe.edu.inicial.ai.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "evaluation_analysis")
public class EvaluationAnalysis {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "evaluation_id")
    private BimestralEvaluation evaluation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AreaCurricular area;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competency_id")
    private Competency competency;

    @Column(length = 4000)
    private String achievedSummary;

    @Column(length = 4000)
    private String difficultySummary;

    @Column(length = 4000)
    private String needsSummary;

    @Column(length = 4000)
    private String recommendation;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected EvaluationAnalysis() {
    }

    public EvaluationAnalysis(BimestralEvaluation evaluation, AreaCurricular area, Competency competency,
                              String achievedSummary, String difficultySummary, String needsSummary, String recommendation) {
        this.evaluation = evaluation;
        this.area = area;
        this.competency = competency;
        update(achievedSummary, difficultySummary, needsSummary, recommendation);
    }

    public Long getId() { return id; }
    public BimestralEvaluation getEvaluation() { return evaluation; }
    public AreaCurricular getArea() { return area; }
    public Competency getCompetency() { return competency; }
    public String getAchievedSummary() { return achievedSummary; }
    public String getDifficultySummary() { return difficultySummary; }
    public String getNeedsSummary() { return needsSummary; }
    public String getRecommendation() { return recommendation; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void update(String achievedSummary, String difficultySummary, String needsSummary, String recommendation) {
        this.achievedSummary = achievedSummary;
        this.difficultySummary = difficultySummary;
        this.needsSummary = needsSummary;
        this.recommendation = recommendation;
    }
}
