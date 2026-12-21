package com.lde.service;

import com.lde.dto.PaymentRequest;
import com.lde.dto.PaymentResponse;
import com.lde.entity.AuditLog;
import com.lde.entity.LoanRepaymentSchedule;
import com.lde.repository.AuditLogRepository;
import com.lde.repository.LoanRepaymentScheduleRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class PaymentProcessingService {

    private final LoanRepaymentScheduleRepository scheduleRepository;
    private final AuditLogRepository auditLogRepository;

    public PaymentProcessingService(
            LoanRepaymentScheduleRepository scheduleRepository,
            AuditLogRepository auditLogRepository) {

        this.scheduleRepository = scheduleRepository;
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public PaymentResponse recordPayment(
            Long applicationId,
            Integer installmentNumber,
            PaymentRequest request) {

        if (applicationId == null || applicationId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid loan application ID.");
        }

        if (installmentNumber == null || installmentNumber <= 0) {
            throw new IllegalArgumentException(
                    "Invalid installment number.");
        }

        if (request == null || request.amount() == null
                || request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero.");
        }

        if (request.paidBy() == null || request.paidBy().isBlank()) {
            throw new IllegalArgumentException(
                    "PaidBy is required.");
        }

        LoanRepaymentSchedule schedule =
                scheduleRepository
                        .findByLoanApplicationLoanApplicationIdAndInstallmentNumber(
                                applicationId,
                                installmentNumber)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Repayment installment not found."));

        if ("PAID".equalsIgnoreCase(schedule.getPaymentStatus())) {
            throw new IllegalArgumentException(
                    "This installment has already been paid.");
        }

        if (!"PENDING".equalsIgnoreCase(schedule.getPaymentStatus())) {
            throw new IllegalArgumentException(
                    "Only pending installments can be paid.");
        }

        BigDecimal expectedAmount = schedule.getEmiAmount();

        if (request.amount().compareTo(expectedAmount) != 0) {
            throw new IllegalArgumentException(
                    "Payment amount must exactly match the EMI amount: "
                            + expectedAmount);
        }

        String oldStatus = schedule.getPaymentStatus();
        LocalDateTime paidAt = LocalDateTime.now();

        schedule.setPaymentStatus("PAID");
        schedule.setPaidAt(paidAt);

        scheduleRepository.save(schedule);

        AuditLog audit = new AuditLog();
        audit.setEntityName("LoanRepaymentSchedule");
        audit.setEntityId(schedule.getScheduleId());
        audit.setAction("EMI_PAYMENT_RECORDED");
        audit.setOldValues("PaymentStatus=" + oldStatus);
        audit.setNewValues(
                "PaymentStatus=PAID, Amount=" + expectedAmount
                        + ", InstallmentNumber=" + installmentNumber
                        + ", PaidBy=" + request.paidBy()
                        + ", PaidAt=" + paidAt);
        audit.setChangedBy(request.paidBy());

        auditLogRepository.save(audit);

        return new PaymentResponse(
                schedule.getScheduleId(),
                schedule.getLoanApplication().getLoanApplicationId(),
                schedule.getInstallmentNumber(),
                expectedAmount,
                schedule.getPaymentStatus(),
                request.paidBy(),
                schedule.getPaidAt()
        );
    }
}