
package com.lde.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "LoanApplications")
public class LoanApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "LoanApplicationId")
    private Long loanApplicationId;

    @Column(name = "ApplicationNumber", nullable = false, unique = true, length = 30)
    private String applicationNumber;

    @Column(name = "ApplicantName", nullable = false, length = 150)
    private String applicantName;

    @Column(name = "LoanType", nullable = false, length = 30)
    private String loanType;

    @Column(name = "MonthlyIncome", nullable = false, precision = 18, scale = 2)
    private BigDecimal monthlyIncome;

    @Column(name = "ExistingMonthlyEMI", nullable = false, precision = 18, scale = 2)
    private BigDecimal existingMonthlyEMI;

    @Column(name = "CreditScore", nullable = false)
    private Integer creditScore;

    @Column(name = "RequestedLoanAmount", nullable = false, precision = 18, scale = 2)
    private BigDecimal requestedLoanAmount;

    @Column(name = "TenureMonths", nullable = false)
    private Integer tenureMonths;

    @Column(name = "AnnualInterestRate", nullable = false, precision = 5, scale = 2)
    private BigDecimal annualInterestRate;

    @Column(name = "ApplicationStatus", nullable = false, length = 30)
    private String applicationStatus = "SUBMITTED";

    @Column(name = "SubmittedAt")
    private LocalDateTime submittedAt;

    @Column(name = "CreatedAt", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "ModifiedAt", nullable = false)
    private LocalDateTime modifiedAt;

    public LoanApplication() {
    }

    @PrePersist
    public void beforeInsert() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) createdAt = now;
        if (modifiedAt == null) modifiedAt = now;
        if (applicationStatus == null) applicationStatus = "SUBMITTED";
    }

    @PreUpdate
    public void beforeUpdate() {
        modifiedAt = LocalDateTime.now();
    }

    public Long getLoanApplicationId() {
        return loanApplicationId;
    }

    public String getApplicationNumber() {
        return applicationNumber;
    }

    public void setApplicationNumber(String applicationNumber) {
        this.applicationNumber = applicationNumber;
    }

    public String getApplicantName() {
        return applicantName;
    }

    public void setApplicantName(String applicantName) {
        this.applicantName = applicantName;
    }

    public String getLoanType() {
        return loanType;
    }

    public void setLoanType(String loanType) {
        this.loanType = loanType;
    }

    public BigDecimal getMonthlyIncome() {
        return monthlyIncome;
    }

    public void setMonthlyIncome(BigDecimal monthlyIncome) {
        this.monthlyIncome = monthlyIncome;
    }

    public BigDecimal getExistingMonthlyEMI() {
        return existingMonthlyEMI;
    }

    public void setExistingMonthlyEMI(BigDecimal existingMonthlyEMI) {
        this.existingMonthlyEMI = existingMonthlyEMI;
    }

    public Integer getCreditScore() {
        return creditScore;
    }

    public void setCreditScore(Integer creditScore) {
        this.creditScore = creditScore;
    }

    public BigDecimal getRequestedLoanAmount() {
        return requestedLoanAmount;
    }

    public void setRequestedLoanAmount(BigDecimal requestedLoanAmount) {
        this.requestedLoanAmount = requestedLoanAmount;
    }

    public Integer getTenureMonths() {
        return tenureMonths;
    }

    public void setTenureMonths(Integer tenureMonths) {
        this.tenureMonths = tenureMonths;
    }

    public BigDecimal getAnnualInterestRate() {
        return annualInterestRate;
    }

    public void setAnnualInterestRate(BigDecimal annualInterestRate) {
        this.annualInterestRate = annualInterestRate;
    }

    public String getApplicationStatus() {
        return applicationStatus;
    }

    public void setApplicationStatus(String applicationStatus) {
        this.applicationStatus = applicationStatus;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getModifiedAt() {
        return modifiedAt;
    }
}
