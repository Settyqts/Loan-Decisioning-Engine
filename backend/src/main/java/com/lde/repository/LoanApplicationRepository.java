package com.lde.repository;

import com.lde.entity.LoanApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface LoanApplicationRepository
        extends JpaRepository<LoanApplication, Long> {

    Optional<LoanApplication> findByApplicationNumber(String applicationNumber);

    boolean existsByApplicationNumber(String applicationNumber);
}