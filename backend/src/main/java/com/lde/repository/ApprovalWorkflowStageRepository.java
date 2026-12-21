package com.lde.repository;

import com.lde.entity.ApprovalWorkflowStage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ApprovalWorkflowStageRepository
        extends JpaRepository<ApprovalWorkflowStage, Integer> {

    List<ApprovalWorkflowStage>
    findByLoanTypeAndRiskCategoryAndIsActiveTrueOrderByStageOrderAsc(
            String loanType,
            String riskCategory
    );
}