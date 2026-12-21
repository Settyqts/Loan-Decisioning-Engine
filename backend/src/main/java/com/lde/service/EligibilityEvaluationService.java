package com.lde.service;

import com.lde.entity.DecisionEvaluation;
import com.lde.entity.EligibilityRule;
import com.lde.entity.LoanApplication;
import com.lde.repository.DecisionEvaluationRepository;
import com.lde.repository.EligibilityRuleRepository;
import com.lde.repository.LoanApplicationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class EligibilityEvaluationService {

    private final LoanApplicationRepository loanRepository;
    private final EligibilityRuleRepository ruleRepository;
    private final DecisionEvaluationRepository decisionRepository;

    public EligibilityEvaluationService(
            LoanApplicationRepository loanRepository,
            EligibilityRuleRepository ruleRepository,
            DecisionEvaluationRepository decisionRepository) {

        this.loanRepository = loanRepository;
        this.ruleRepository = ruleRepository;
        this.decisionRepository = decisionRepository;
    }

    @Transactional
    public DecisionEvaluation evaluate(Long applicationId) {

        LoanApplication application = loanRepository.findById(applicationId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Loan application not found: " + applicationId));

        LocalDate today = LocalDate.now();

        List<EligibilityRule> rules =
                ruleRepository.findByLoanTypeAndIsActiveTrueOrderByPriorityAsc(
                        application.getLoanType().toUpperCase()
                );

        EligibilityRule rule = rules.stream()
                .filter(r -> r.getEffectiveFrom() == null ||
                        !r.getEffectiveFrom().isAfter(today))
                .filter(r -> r.getEffectiveTo() == null ||
                        !r.getEffectiveTo().isBefore(today))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "No active eligibility rule found for loan type: "
                                        + application.getLoanType()
                        ));

        validateApplication(application);

        BigDecimal income = application.getMonthlyIncome();
        BigDecimal existingEmi = application.getExistingMonthlyEMI();
        BigDecimal requestedAmount = application.getRequestedLoanAmount();

        BigDecimal proposedEmi = calculateEmi(
                requestedAmount,
                application.getAnnualInterestRate(),
                application.getTenureMonths()
        );

        BigDecimal totalMonthlyEmi = existingEmi.add(proposedEmi);

        BigDecimal foirRatio = totalMonthlyEmi
                .divide(income, 6, RoundingMode.HALF_UP);

        BigDecimal loanToIncomeRatio = requestedAmount
                .divide(income, 6, RoundingMode.HALF_UP);

        boolean incomeEligible =
                income.compareTo(rule.getMinMonthlyIncome()) >= 0;

        boolean creditEligible =
                application.getCreditScore() >= rule.getMinCreditScore();

        boolean foirEligible =
                foirRatio.compareTo(rule.getMaxFOIRRatio()) <= 0;

        boolean loanAmountEligible =
                loanToIncomeRatio.compareTo(
                        rule.getMaxLoanToMonthlyIncomeMultiplier()
                ) <= 0;

        boolean eligible = incomeEligible
                && creditEligible
                && foirEligible
                && loanAmountEligible;

        String riskCategory = classifyRisk(
                application.getCreditScore(),
                foirRatio,
                rule
        );

        StringBuilder reason = new StringBuilder();

        if (!incomeEligible) {
            reason.append("Monthly income is below the minimum requirement. ");
        }

        if (!creditEligible) {
            reason.append("Credit score is below the minimum requirement. ");
        }

        if (!foirEligible) {
            reason.append("FOIR exceeds the permitted maximum. ");
        }

        if (!loanAmountEligible) {
            reason.append("Requested loan amount exceeds the permitted income multiplier. ");
        }

        if (eligible) {
            reason.append("Applicant satisfies all configured eligibility conditions.");
        } else {
            reason.append("Applicant does not satisfy all eligibility conditions.");
        }

        DecisionEvaluation decision = new DecisionEvaluation();

        decision.setLoanApplication(application);
        decision.setEligibilityRule(rule);
        decision.setFoirRatio(foirRatio);
        decision.setLoanToMonthlyIncomeRatio(loanToIncomeRatio);
        decision.setIsEligible(eligible);
        decision.setRiskCategory(riskCategory);
        decision.setDecisionReason(reason.toString());
        decision.setEvaluatedAt(LocalDateTime.now());

        return decisionRepository.save(decision);
    }

    private BigDecimal calculateEmi(
            BigDecimal principal,
            BigDecimal annualInterestRate,
            Integer tenureMonths) {

        double monthlyRate = annualInterestRate.doubleValue() / 1200.0;
        double months = tenureMonths.doubleValue();

        if (monthlyRate == 0.0) {
            return principal.divide(
                    BigDecimal.valueOf(tenureMonths),
                    2,
                    RoundingMode.HALF_UP
            );
        }

        double factor = Math.pow(1.0 + monthlyRate, months);

        double emi = principal.doubleValue()
                * monthlyRate * factor / (factor - 1.0);

        return BigDecimal.valueOf(emi)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private String classifyRisk(
            Integer creditScore,
            BigDecimal foirRatio,
            EligibilityRule rule) {

        if (creditScore >= rule.getLowRiskMinCreditScore()
                && foirRatio.compareTo(
                        rule.getLowRiskMaxFOIRRatio()) <= 0) {
            return "LOW";
        }

        if (creditScore >= rule.getMediumRiskMinCreditScore()
                && foirRatio.compareTo(
                        rule.getMediumRiskMaxFOIRatio()) <= 0) {
            return "MEDIUM";
        }

        return "HIGH";
    }

    private void validateApplication(LoanApplication application) {

        if (application.getMonthlyIncome() == null
                || application.getMonthlyIncome().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Monthly income must be greater than zero.");
        }

        if (application.getExistingMonthlyEMI() == null
                || application.getExistingMonthlyEMI().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Existing EMI cannot be negative.");
        }

        if (application.getRequestedLoanAmount() == null
                || application.getRequestedLoanAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Requested loan amount must be greater than zero.");
        }

        if (application.getCreditScore() == null
                || application.getCreditScore() < 300
                || application.getCreditScore() > 900) {
            throw new IllegalArgumentException("Credit score must be between 300 and 900.");
        }

        if (application.getTenureMonths() == null
                || application.getTenureMonths() <= 0) {
            throw new IllegalArgumentException("Loan tenure must be greater than zero.");
        }

        if (application.getAnnualInterestRate() == null
                || application.getAnnualInterestRate().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Annual interest rate cannot be negative.");
        }
    }
}