package com.lde.repository;

import com.lde.entity.ApprovalAction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ApprovalActionRepository extends JpaRepository<ApprovalAction, Long> {

    List<ApprovalAction> findByLoanApplicationLoanApplicationIdOrderByCreatedAtAsc(
            Long loanApplicationId
    );

    boolean existsByLoanApplicationLoanApplicationIdAndStageStageId(
            Long loanApplicationId,
            Integer stageId
    );

    Optional<ApprovalAction>
    findTopByLoanApplicationLoanApplicationIdAndApprovalStatusOrderByCreatedAtDesc(
            Long loanApplicationId,
            String approvalStatus
    );
}