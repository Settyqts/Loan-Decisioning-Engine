package com.lde.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "ApprovalWorkflowStages", schema = "dbo")
public class ApprovalWorkflowStage {

    @Id
    @Column(name = "StageId")
    private Integer stageId;

    @Column(name = "LoanType", nullable = false)
    private String loanType;

    @Column(name = "RiskCategory", nullable = false)
    private String riskCategory;

    @Column(name = "StageOrder", nullable = false)
    private Integer stageOrder;

    @Column(name = "StageName", nullable = false)
    private String stageName;

    @Column(name = "RequiredRole", nullable = false)
    private String requiredRole;

    @Column(name = "IsActive", nullable = false)
    private Boolean isActive;

    public ApprovalWorkflowStage() {
    }

    public Integer getStageId() {
        return stageId;
    }

    public String getLoanType() {
        return loanType;
    }

    public String getRiskCategory() {
        return riskCategory;
    }

    public Integer getStageOrder() {
        return stageOrder;
    }

    public String getStageName() {
        return stageName;
    }

    public String getRequiredRole() {
        return requiredRole;
    }

    public Boolean getIsActive() {
        return isActive;
    }
}