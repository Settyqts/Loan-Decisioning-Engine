package com.lde.service;

import com.lde.dto.RepaymentScheduleResponse;
import com.lde.entity.LoanApplication;
import com.lde.entity.LoanRepaymentSchedule;
import com.lde.repository.LoanApplicationRepository;
import com.lde.repository.LoanRepaymentScheduleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
public class RepaymentScheduleService {

    private static final int SCALE = 2;
    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

    private final LoanApplicationRepository applicationRepository;
    private final LoanRepaymentScheduleRepository scheduleRepository;

    public RepaymentScheduleService(
            LoanApplicationRepository applicationRepository,
            LoanRepaymentScheduleRepository scheduleRepository) {
        this.applicationRepository = applicationRepository;
        this.scheduleRepository = scheduleRepository;
    }

    @Transactional
    public List<RepaymentScheduleResponse> generateSchedule(Long applicationId) {

        LoanApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Loan application not found: " + applicationId));

        if (!"APPROVED".equalsIgnoreCase(application.getApplicationStatus())) {
            throw new IllegalArgumentException(
                    "Repayment schedule can only be generated for an approved loan.");
        }

        if (scheduleRepository.existsByLoanApplicationLoanApplicationId(applicationId)) {
            throw new IllegalArgumentException(
                    "Repayment schedule already exists for this application.");
        }

        BigDecimal principal = application.getRequestedLoanAmount()
                .setScale(SCALE, ROUNDING);

        int tenure = application.getTenureMonths();

        BigDecimal annualRate = application.getAnnualInterestRate();

        if (principal.compareTo(BigDecimal.ZERO) <= 0 || tenure <= 0
                || annualRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Loan amount, tenure or interest rate is invalid.");
        }

        BigDecimal monthlyRate = annualRate
                .divide(new BigDecimal("1200"), 12, ROUNDING);

        BigDecimal emi = calculateEmi(principal, monthlyRate, tenure);

        BigDecimal outstanding = principal;
        LocalDate firstDueDate = LocalDate.now().plusMonths(1);

        for (int month = 1; month <= tenure; month++) {

            BigDecimal openingBalance = outstanding;

            BigDecimal interest = openingBalance
                    .multiply(monthlyRate)
                    .setScale(SCALE, ROUNDING);

            BigDecimal installment;
            BigDecimal principalPaid;

            if (month == tenure) {
                installment = openingBalance.add(interest)
                        .setScale(SCALE, ROUNDING);
                principalPaid = openingBalance;
            } else {
                installment = emi;
                principalPaid = installment.subtract(interest)
                        .setScale(SCALE, ROUNDING);

                if (principalPaid.compareTo(BigDecimal.ZERO) < 0) {
                    throw new IllegalArgumentException(
                            "Calculated principal repayment is invalid.");
                }

                if (principalPaid.compareTo(openingBalance) > 0) {
                    principalPaid = openingBalance;
                    installment = principalPaid.add(interest)
                            .setScale(SCALE, ROUNDING);
                }
            }

            BigDecimal closingBalance = openingBalance
                    .subtract(principalPaid)
                    .setScale(SCALE, ROUNDING);

            if (month == tenure) {
                closingBalance = BigDecimal.ZERO.setScale(SCALE, ROUNDING);
            }

            LoanRepaymentSchedule schedule = new LoanRepaymentSchedule();
            schedule.setLoanApplication(application);
            schedule.setInstallmentNumber(month);
            schedule.setDueDate(firstDueDate.plusMonths(month - 1L));
            schedule.setOpeningBalance(openingBalance);
            schedule.setEmiAmount(installment);
            schedule.setPrincipalAmount(principalPaid);
            schedule.setInterestAmount(interest);
            schedule.setClosingBalance(closingBalance);
            schedule.setPaymentStatus("PENDING");

            scheduleRepository.save(schedule);

            outstanding = closingBalance;
        }

        return getSchedule(applicationId);
    }

    @Transactional(readOnly = true)
    public List<RepaymentScheduleResponse> getSchedule(Long applicationId) {

        if (!applicationRepository.existsById(applicationId)) {
            throw new IllegalArgumentException(
                    "Loan application not found: " + applicationId);
        }

        return scheduleRepository
                .findByLoanApplicationLoanApplicationIdOrderByInstallmentNumberAsc(
                        applicationId)
                .stream()
                .map(schedule -> new RepaymentScheduleResponse(
                        schedule.getScheduleId(),
                        schedule.getLoanApplication().getLoanApplicationId(),
                        schedule.getInstallmentNumber(),
                        schedule.getDueDate(),
                        schedule.getOpeningBalance(),
                        schedule.getEmiAmount(),
                        schedule.getPrincipalAmount(),
                        schedule.getInterestAmount(),
                        schedule.getClosingBalance(),
                        schedule.getPaymentStatus()
                ))
                .toList();
    }

    private BigDecimal calculateEmi(
            BigDecimal principal,
            BigDecimal monthlyRate,
            int tenure) {

        if (monthlyRate.compareTo(BigDecimal.ZERO) == 0) {
            return principal.divide(
                    BigDecimal.valueOf(tenure), SCALE, ROUNDING);
        }

        double rate = monthlyRate.doubleValue();

        double power = Math.pow(1.0 + rate, tenure);

        double emiValue = principal.doubleValue()
                * rate * power / (power - 1.0);

        return BigDecimal.valueOf(emiValue)
                .setScale(SCALE, ROUNDING);
    }
}