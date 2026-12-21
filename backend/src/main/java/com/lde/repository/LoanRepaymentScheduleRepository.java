package com.lde.repository;

import com.lde.entity.LoanRepaymentSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LoanRepaymentScheduleRepository
        extends JpaRepository<LoanRepaymentSchedule, Long> {

    List<LoanRepaymentSchedule>
    findByLoanApplicationLoanApplicationIdOrderByInstallmentNumberAsc(
            Long loanApplicationId
    );

    boolean existsByLoanApplicationLoanApplicationId(
            Long loanApplicationId
    );

    Optional<LoanRepaymentSchedule>
    findByLoanApplicationLoanApplicationIdAndInstallmentNumber(
            Long loanApplicationId,
            Integer installmentNumber
    );
}