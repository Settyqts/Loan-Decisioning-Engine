package com.lde.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "EligibilityRules", schema = "dbo")
public class EligibilityRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "RuleId")
    private Integer ruleId;

    @Column(name = "RuleCode", nullable = false, unique = true)
    private String ruleCode;

    @Column(name = "LoanType", nullable = false)
    private String loanType;

    @Column(name = "MinMonthlyIncome", nullable = false)
    private BigDecimal minMonthlyIncome;

    @Column(name = "MinCreditScore", nullable = false)
    private Integer minCreditScore;

    @Column(name = "MaxFOIRRatio", nullable = false)
    private BigDecimal maxFOIRRatio;

    @Column(name = "MaxLoanToMonthlyIncomeMultiplier", nullable = false)
    private BigDecimal maxLoanToMonthlyIncomeMultiplier;

    @Column(name = "LowRiskMinCreditScore", nullable = false)
    private Integer lowRiskMinCreditScore;

    @Column(name = "MediumRiskMinCreditScore", nullable = false)
    private Integer mediumRiskMinCreditScore;

    @Column(name = "LowRiskMaxFOIRRatio", nullable = false)
    private BigDecimal lowRiskMaxFOIRRatio;

    @Column(name = "MediumRiskMaxFOIRatio", nullable = false)
    private BigDecimal mediumRiskMaxFoirRatio;

    @Column(name = "Priority")
    private Integer priority;

    @Column(name = "IsActive")
    private Boolean isActive;

    @Column(name = "EffectiveFrom")
    private LocalDate effectiveFrom;

    @Column(name = "EffectiveTo")
    private LocalDate effectiveTo;

    @Column(name = "CreatedAt")
    private LocalDateTime createdAt;

    public Integer getRuleId() {
        return ruleId;
    }

    public String getRuleCode() {
        return ruleCode;
    }

    public String getLoanType() {
        return loanType;
    }

    public BigDecimal getMinMonthlyIncome() {
        return minMonthlyIncome;
    }

    public Integer getMinCreditScore() {
        return minCreditScore;
    }

    public BigDecimal getMaxFOIRRatio() {
        return maxFOIRRatio;
    }

    public BigDecimal getMaxLoanToMonthlyIncomeMultiplier() {
        return maxLoanToMonthlyIncomeMultiplier;
    }

    public Integer getLowRiskMinCreditScore() {
        return lowRiskMinCreditScore;
    }

    public Integer getMediumRiskMinCreditScore() {
        return mediumRiskMinCreditScore;
    }

    public BigDecimal getLowRiskMaxFOIRRatio() {
        return lowRiskMaxFOIRRatio;
    }

    public BigDecimal getMediumRiskMaxFOIRatio() {
        return mediumRiskMaxFoirRatio;
    }

    public Integer getPriority() {
        return priority;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public LocalDate getEffectiveFrom() {
        return effectiveFrom;
    }

    public LocalDate getEffectiveTo() {
        return effectiveTo;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
