package com.lde.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RepaymentScheduleResponse(
        Long scheduleId,
        Long loanApplicationId,
        Integer installmentNumber,
        LocalDate dueDate,
        BigDecimal openingBalance,
        BigDecimal emiAmount,
        BigDecimal principalAmount,
        BigDecimal interestAmount,
        BigDecimal closingBalance,
        String paymentStatus
) {}