package com.lde.repository;

import com.lde.entity.EligibilityRule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EligibilityRuleRepository
        extends JpaRepository<EligibilityRule, Integer> {

    List<EligibilityRule> findByLoanTypeAndIsActiveTrueOrderByPriorityAsc(
            String loanType
    );
}