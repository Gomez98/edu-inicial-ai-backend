package pe.edu.inicial.ai.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "improvement_plan_rows")
public class ImprovementPlanRow {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "evaluation_id")
    private BimestralEvaluation evaluation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AreaCurricular area;

    @Column(length = 3000)
    private String problem;

    @Column(length = 3000)
    private String goal;

    @Column(length = 3000)
    private String improvementAction;

    @Column(length = 4000)
    private String activities;

    @Column(length = 3000)
    private String correctiveActions;

    @Column(length = 1000)
    private String responsible;

    @Column(length = 1000)
    private String schedule;

    @Column(length = 2000)
    private String evidence;

    protected ImprovementPlanRow() {
    }

    public ImprovementPlanRow(BimestralEvaluation evaluation, AreaCurricular area, String problem, String goal,
                              String improvementAction, String activities, String correctiveActions,
                              String responsible, String schedule, String evidence) {
        this.evaluation = evaluation;
        this.area = area;
        update(problem, goal, improvementAction, activities, correctiveActions, responsible, schedule, evidence);
    }

    public Long getId() { return id; }
    public BimestralEvaluation getEvaluation() { return evaluation; }
    public AreaCurricular getArea() { return area; }
    public String getProblem() { return problem; }
    public String getGoal() { return goal; }
    public String getImprovementAction() { return improvementAction; }
    public String getActivities() { return activities; }
    public String getCorrectiveActions() { return correctiveActions; }
    public String getResponsible() { return responsible; }
    public String getSchedule() { return schedule; }
    public String getEvidence() { return evidence; }

    public void update(String problem, String goal, String improvementAction, String activities, String correctiveActions,
                       String responsible, String schedule, String evidence) {
        this.problem = problem;
        this.goal = goal;
        this.improvementAction = improvementAction;
        this.activities = activities;
        this.correctiveActions = correctiveActions;
        this.responsible = responsible;
        this.schedule = schedule;
        this.evidence = evidence;
    }
}
