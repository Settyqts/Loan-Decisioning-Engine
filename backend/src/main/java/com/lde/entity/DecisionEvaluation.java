
package com.lde.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "DecisionEvaluations")
public class DecisionEvaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "EvaluationId")
    private Long evaluationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "LoanApplicationId", nullable = false)
    private LoanApplication loanApplication;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "RuleId", nullable = false)
    private EligibilityRule eligibilityRule;

    @Column(name = "FOIRRatio", nullable = false)
    private BigDecimal foirRatio;

    @Column(name = "LoanToMonthlyIncomeRatio", nullable = false)
    private BigDecimal loanToMonthlyIncomeRatio;

    @Column(name = "IsEligible", nullable = false)
    private Boolean isEligible;

    @Column(name = "RiskCategory", nullable = false)
    private String riskCategory;

    @Column(name = "DecisionReason", length = 2000)
    private String decisionReason;

    @Column(name = "EvaluatedAt", nullable = false)
    private LocalDateTime evaluatedAt;

    public Long getEvaluationId() {
        return evaluationId;
    }

    public LoanApplication getLoanApplication() {
        return loanApplication;
    }

    public void setLoanApplication(LoanApplication loanApplication) {
        this.loanApplication = loanApplication;
    }

    public EligibilityRule getEligibilityRule() {
        return eligibilityRule;
    }

    public void setEligibilityRule(EligibilityRule eligibilityRule) {
        this.eligibilityRule = eligibilityRule;
    }

    public BigDecimal getFoirRatio() {
        return foirRatio;
    }

    public void setFoirRatio(BigDecimal foirRatio) {
        this.foirRatio = foirRatio;
    }

    public BigDecimal getLoanToMonthlyIncomeRatio() {
        return loanToMonthlyIncomeRatio;
    }

    public void setLoanToMonthlyIncomeRatio(BigDecimal loanToMonthlyIncomeRatio) {
        this.loanToMonthlyIncomeRatio = loanToMonthlyIncomeRatio;
    }

    public Boolean getIsEligible() {
        return isEligible;
    }

    public void setIsEligible(Boolean eligible) {
        isEligible = eligible;
    }

    public String getRiskCategory() {
        return riskCategory;
    }

    public void setRiskCategory(String riskCategory) {
        this.riskCategory = riskCategory;
    }

    public String getDecisionReason() {
        return decisionReason;
    }

    public void setDecisionReason(String decisionReason) {
        this.decisionReason = decisionReason;
    }

    public LocalDateTime getEvaluatedAt() {
        return evaluatedAt;
    }

    public void setEvaluatedAt(LocalDateTime evaluatedAt) {
        this.evaluatedAt = evaluatedAt;
    }
}
