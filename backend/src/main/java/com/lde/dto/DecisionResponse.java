package com.lde.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DecisionResponse(
    Long evaluationId,
    Long loanApplicationId,
    Boolean eligible,
    String riskCategory,
    BigDecimal foirRatio,
    BigDecimal loanToMonthlyIncomeRatio,
    String decisionReason,
    LocalDateTime evaluatedAt
) {}