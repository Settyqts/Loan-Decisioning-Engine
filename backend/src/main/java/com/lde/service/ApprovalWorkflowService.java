package com.lde.service;

import com.lde.dto.ApprovalActionRequest;
import com.lde.dto.ApprovalActionResponse;
import com.lde.entity.*;
import com.lde.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ApprovalWorkflowService {

    private final LoanApplicationRepository applicationRepository;
    private final DecisionEvaluationRepository decisionRepository;
    private final ApprovalWorkflowStageRepository stageRepository;
    private final ApprovalActionRepository actionRepository;
    private final AuditLogRepository auditLogRepository;

    public ApprovalWorkflowService(
            LoanApplicationRepository applicationRepository,
            DecisionEvaluationRepository decisionRepository,
            ApprovalWorkflowStageRepository stageRepository,
            ApprovalActionRepository actionRepository,
            AuditLogRepository auditLogRepository) {

        this.applicationRepository = applicationRepository;
        this.decisionRepository = decisionRepository;
        this.stageRepository = stageRepository;
        this.actionRepository = actionRepository;
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public List<ApprovalActionResponse> startWorkflow(Long applicationId) {

        LoanApplication application = applicationRepository
                .findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Loan application not found: " + applicationId));

        List<ApprovalAction> existingActions =
                actionRepository
                        .findByLoanApplicationLoanApplicationIdOrderByCreatedAtAsc(
                                applicationId);

        if (!existingActions.isEmpty()) {
            throw new IllegalArgumentException(
                    "Approval workflow has already been started.");
        }

        List<DecisionEvaluation> evaluations =
                decisionRepository
                        .findByLoanApplicationLoanApplicationIdOrderByEvaluatedAtDesc(
                                applicationId);

        if (evaluations.isEmpty()) {
            throw new IllegalArgumentException(
                    "Evaluate loan eligibility before starting approval.");
        }

        DecisionEvaluation evaluation = evaluations.get(0);

        if (!Boolean.TRUE.equals(evaluation.getIsEligible())) {
            application.setApplicationStatus("REJECTED");
            applicationRepository.save(application);

            saveAudit(
                    applicationId,
                    "WORKFLOW_NOT_STARTED",
                    null,
                    "REJECTED",
                    "SYSTEM"
            );

            return List.of();
        }

        List<ApprovalWorkflowStage> stages =
                stageRepository
                        .findByLoanTypeAndRiskCategoryAndIsActiveTrueOrderByStageOrderAsc(
                                application.getLoanType().toUpperCase(),
                                evaluation.getRiskCategory().toUpperCase());

        if (stages.isEmpty()) {
            throw new IllegalArgumentException(
                    "No active approval stages configured for this loan type and risk category.");
        }

        ApprovalAction firstAction = new ApprovalAction();
        firstAction.setLoanApplication(application);
        firstAction.setStage(stages.get(0));
        firstAction.setApprovalStatus("PENDING");

        actionRepository.save(firstAction);

        application.setApplicationStatus("PENDING_APPROVAL");
        applicationRepository.save(application);

        saveAudit(
                applicationId,
                "APPROVAL_WORKFLOW_STARTED",
                null,
                "PENDING_APPROVAL",
                "SYSTEM"
        );

        return getWorkflow(applicationId);
    }

    @Transactional
    public List<ApprovalActionResponse> processAction(
            Long applicationId,
            ApprovalActionRequest request) {

        if (request == null
                || request.approverUsername() == null
                || request.approverUsername().isBlank()
                || request.approverRole() == null
                || request.approverRole().isBlank()
                || request.decision() == null) {
            throw new IllegalArgumentException(
                    "Approver username, role and decision are required.");
        }

        String decision = request.decision().trim().toUpperCase();

        if (!decision.equals("APPROVE") && !decision.equals("REJECT")) {
            throw new IllegalArgumentException(
                    "Decision must be APPROVE or REJECT.");
        }

        LoanApplication application = applicationRepository
                .findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Loan application not found: " + applicationId));

        ApprovalAction currentAction = actionRepository
                .findTopByLoanApplicationLoanApplicationIdAndApprovalStatusOrderByCreatedAtDesc(
                        applicationId,
                        "PENDING")
                .orElseThrow(() -> new IllegalArgumentException(
                        "No pending approval action found."));

        String requiredRole = currentAction.getStage()
                .getRequiredRole();

        if (!requiredRole.equalsIgnoreCase(request.approverRole().trim())) {
            throw new IllegalArgumentException(
                    "This approval stage requires role: " + requiredRole);
        }

        String oldStatus = currentAction.getApprovalStatus();

        currentAction.setApprovalStatus(
                decision.equals("APPROVE") ? "APPROVED" : "REJECTED");

        currentAction.setApproverUsername(request.approverUsername().trim());
        currentAction.setComments(request.comments());
        currentAction.setActionAt(LocalDateTime.now());

        actionRepository.save(currentAction);

        saveAudit(
                applicationId,
                "APPROVAL_ACTION",
                oldStatus,
                currentAction.getApprovalStatus(),
                request.approverUsername()
        );

        if (decision.equals("REJECT")) {

            application.setApplicationStatus("REJECTED");
            applicationRepository.save(application);

            saveAudit(
                    applicationId,
                    "APPLICATION_REJECTED",
                    "PENDING_APPROVAL",
                    "REJECTED",
                    request.approverUsername()
            );

            return getWorkflow(applicationId);
        }

        List<ApprovalWorkflowStage> stages =
                stageRepository
                        .findByLoanTypeAndRiskCategoryAndIsActiveTrueOrderByStageOrderAsc(
                                application.getLoanType().toUpperCase(),
                                currentAction.getStage()
                                        .getRiskCategory().toUpperCase());

        ApprovalWorkflowStage nextStage = stages.stream()
                .filter(stage -> stage.getStageOrder()
                        > currentAction.getStage().getStageOrder())
                .findFirst()
                .orElse(null);

        if (nextStage != null) {

            ApprovalAction nextAction = new ApprovalAction();
            nextAction.setLoanApplication(application);
            nextAction.setStage(nextStage);
            nextAction.setApprovalStatus("PENDING");

            actionRepository.save(nextAction);

        } else {

            application.setApplicationStatus("APPROVED");
            applicationRepository.save(application);

            saveAudit(
                    applicationId,
                    "APPLICATION_APPROVED",
                    "PENDING_APPROVAL",
                    "APPROVED",
                    request.approverUsername()
            );
        }

        return getWorkflow(applicationId);
    }

    @Transactional(readOnly = true)
    public List<ApprovalActionResponse> getWorkflow(Long applicationId) {

        if (!applicationRepository.existsById(applicationId)) {
            throw new IllegalArgumentException(
                    "Loan application not found: " + applicationId);
        }

        return actionRepository
                .findByLoanApplicationLoanApplicationIdOrderByCreatedAtAsc(
                        applicationId)
                .stream()
                .map(action -> new ApprovalActionResponse(
                        action.getApprovalActionId(),
                        action.getStage().getStageId(),
                        action.getStage().getStageName(),
                        action.getStage().getStageOrder(),
                        action.getStage().getRequiredRole(),
                        action.getApprovalStatus(),
                        action.getApproverUsername(),
                        action.getComments(),
                        action.getActionAt()
                ))
                .toList();
    }

    private void saveAudit(
            Long applicationId,
            String action,
            String oldValues,
            String newValues,
            String changedBy) {

        AuditLog log = new AuditLog();
        log.setEntityName("LoanApplication");
        log.setEntityId(applicationId);
        log.setAction(action);
        log.setOldValues(oldValues);
        log.setNewValues(newValues);
        log.setChangedBy(changedBy);

        auditLogRepository.save(log);
    }
}