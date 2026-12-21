package com.lde.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "ApprovalActions", schema = "dbo")
public class ApprovalAction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ApprovalActionId")
    private Long approvalActionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "LoanApplicationId", nullable = false)
    private LoanApplication loanApplication;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "StageId", nullable = false)
    private ApprovalWorkflowStage stage;

    @Column(name = "ApproverUsername")
    private String approverUsername;

    @Column(name = "ApprovalStatus", nullable = false)
    private String approvalStatus;

    @Column(name = "Comments")
    private String comments;

    @Column(name = "ActionAt")
    private LocalDateTime actionAt;

    @Column(name = "CreatedAt", nullable = false)
    private LocalDateTime createdAt;

    public ApprovalAction() {
    }

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getApprovalActionId() {
        return approvalActionId;
    }

    public LoanApplication getLoanApplication() {
        return loanApplication;
    }

    public void setLoanApplication(LoanApplication loanApplication) {
        this.loanApplication = loanApplication;
    }

    public ApprovalWorkflowStage getStage() {
        return stage;
    }

    public void setStage(ApprovalWorkflowStage stage) {
        this.stage = stage;
    }

    public String getApproverUsername() {
        return approverUsername;
    }

    public void setApproverUsername(String approverUsername) {
        this.approverUsername = approverUsername;
    }

    public String getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public LocalDateTime getActionAt() {
        return actionAt;
    }

    public void setActionAt(LocalDateTime actionAt) {
        this.actionAt = actionAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}