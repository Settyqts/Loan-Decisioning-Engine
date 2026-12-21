package com.lde.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "LoanRepaymentSchedules", schema = "dbo")
public class LoanRepaymentSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ScheduleId")
    private Long scheduleId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "LoanApplicationId", nullable = false)
    private LoanApplication loanApplication;

    @Column(name = "InstallmentNumber", nullable = false)
    private Integer installmentNumber;

    @Column(name = "DueDate", nullable = false)
    private LocalDate dueDate;

    @Column(name = "OpeningBalance", nullable = false)
    private BigDecimal openingBalance;

    @Column(name = "EMIAmount", nullable = false)
    private BigDecimal emiAmount;

    @Column(name = "PrincipalAmount", nullable = false)
    private BigDecimal principalAmount;

    @Column(name = "InterestAmount", nullable = false)
    private BigDecimal interestAmount;

    @Column(name = "ClosingBalance", nullable = false)
    private BigDecimal closingBalance;

    @Column(name = "PaymentStatus", nullable = false)
    private String paymentStatus;

    @Column(name = "PaidAt")
    private LocalDateTime paidAt;

    public LoanRepaymentSchedule() {}

    public Long getScheduleId() { return scheduleId; }
    public LoanApplication getLoanApplication() { return loanApplication; }
    public void setLoanApplication(LoanApplication loanApplication) { this.loanApplication = loanApplication; }
    public Integer getInstallmentNumber() { return installmentNumber; }
    public void setInstallmentNumber(Integer installmentNumber) { this.installmentNumber = installmentNumber; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public BigDecimal getOpeningBalance() { return openingBalance; }
    public void setOpeningBalance(BigDecimal openingBalance) { this.openingBalance = openingBalance; }
    public BigDecimal getEmiAmount() { return emiAmount; }
    public void setEmiAmount(BigDecimal emiAmount) { this.emiAmount = emiAmount; }
    public BigDecimal getPrincipalAmount() { return principalAmount; }
    public void setPrincipalAmount(BigDecimal principalAmount) { this.principalAmount = principalAmount; }
    public BigDecimal getInterestAmount() { return interestAmount; }
    public void setInterestAmount(BigDecimal interestAmount) { this.interestAmount = interestAmount; }
    public BigDecimal getClosingBalance() { return closingBalance; }
    public void setClosingBalance(BigDecimal closingBalance) { this.closingBalance = closingBalance; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public LocalDateTime getPaidAt() { return paidAt; }
    public void setPaidAt(LocalDateTime paidAt) { this.paidAt = paidAt; }
}