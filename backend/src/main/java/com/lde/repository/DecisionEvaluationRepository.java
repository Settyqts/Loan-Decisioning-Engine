package com.lde.repository;

import com.lde.entity.DecisionEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DecisionEvaluationRepository
        extends JpaRepository<DecisionEvaluation, Long> {

    List<DecisionEvaluation> findByLoanApplicationLoanApplicationIdOrderByEvaluatedAtDesc(
            Long loanApplicationId
    );
}