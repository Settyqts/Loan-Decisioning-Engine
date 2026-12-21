package com.lde.dto;

import java.math.BigDecimal;

public record PaymentRequest(
        BigDecimal amount,
        String paidBy
) {}