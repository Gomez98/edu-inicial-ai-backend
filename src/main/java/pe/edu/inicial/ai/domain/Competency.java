package pe.edu.inicial.ai.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "competency")
public class Competency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Área curricular como tabla.
     * Ejemplo: Comunicación, Matemática, Personal Social.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "area_id", nullable = false)
    private CurricularArea area;

    /**
     * Código del área para mantener compatibilidad con el enum AreaCurricular.
     * Ejemplo: COMUNICACION, MATEMATICA, PERSONAL_SOCIAL.
     */
    @Column(name = "area", nullable = false, length = 80)
    private String areaCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "cycle", nullable = false, length = 20)
    private EducationCycle cycle;

    @Column(nullable = false, length = 500)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "min_age_months", nullable = false)
    private Integer minAgeMonths;

    @Column(name = "max_age_months", nullable = false)
    private Integer maxAgeMonths;

    @Column(columnDefinition = "TEXT")
    private String capacities;

    @Column(columnDefinition = "TEXT")
    private String performances;

    @Column(name = "evaluation_criteria", columnDefinition = "TEXT")
    private String evaluationCriteria;

    @Column(name = "didactic_process", columnDefinition = "TEXT")
    private String didacticProcess;

    @Column(columnDefinition = "TEXT")
    private String standard;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    protected Competency() {
    }

    public Competency(
            CurricularArea area,
            EducationCycle cycle,
            String name,
            String description,
            Integer minAgeMonths,
            Integer maxAgeMonths
    ) {
        this.area = area;
        this.areaCode = area != null ? area.getCode() : null;
        this.cycle = cycle;
        this.name = name;
        this.description = description;
        this.minAgeMonths = minAgeMonths;
        this.maxAgeMonths = maxAgeMonths;
    }

    @PrePersist
    @PreUpdate
    public void syncAreaCode() {
        if (this.area != null) {
            this.areaCode = this.area.getCode();
        }
    }

    public Long getId() {
        return id;
    }

    public CurricularArea getArea() {
        return area;
    }

    public String getAreaCode() {
        return areaCode;
    }

    public AreaCurricular getAreaEnum() {
        if (areaCode == null || areaCode.isBlank()) {
            return null;
        }

        try {
            return AreaCurricular.valueOf(areaCode);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    public EducationCycle getCycle() {
        return cycle;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Integer getMinAgeMonths() {
        return minAgeMonths;
    }

    public Integer getMaxAgeMonths() {
        return maxAgeMonths;
    }

    public String getCapacities() {
        return capacities;
    }

    public String getPerformances() {
        return performances;
    }

    public String getEvaluationCriteria() {
        return evaluationCriteria;
    }

    public String getDidacticProcess() {
        return didacticProcess;
    }

    public String getStandard() {
        return standard;
    }

    public boolean isActive() {
        return active;
    }

    public void setArea(CurricularArea area) {
        this.area = area;
        this.areaCode = area != null ? area.getCode() : null;
    }

    public void setCycle(EducationCycle cycle) {
        this.cycle = cycle;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setMinAgeMonths(Integer minAgeMonths) {
        this.minAgeMonths = minAgeMonths;
    }

    public void setMaxAgeMonths(Integer maxAgeMonths) {
        this.maxAgeMonths = maxAgeMonths;
    }

    public void setCapacities(String capacities) {
        this.capacities = capacities;
    }

    public void setPerformances(String performances) {
        this.performances = performances;
    }

    public void setEvaluationCriteria(String evaluationCriteria) {
        this.evaluationCriteria = evaluationCriteria;
    }

    public void setDidacticProcess(String didacticProcess) {
        this.didacticProcess = didacticProcess;
    }

    public void setStandard(String standard) {
        this.standard = standard;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}