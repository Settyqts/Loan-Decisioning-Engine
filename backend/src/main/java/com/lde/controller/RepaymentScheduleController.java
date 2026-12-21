package com.lde.controller;

import com.lde.dto.PaymentRequest;
import com.lde.dto.PaymentResponse;
import com.lde.dto.RepaymentScheduleResponse;
import com.lde.service.PaymentProcessingService;
import com.lde.service.RepaymentScheduleService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/repayments")
public class RepaymentScheduleController {

    private final RepaymentScheduleService repaymentService;
    private final PaymentProcessingService paymentService;

    public RepaymentScheduleController(
            RepaymentScheduleService repaymentService,
            PaymentProcessingService paymentService) {

        this.repaymentService = repaymentService;
        this.paymentService = paymentService;
    }

    @PostMapping("/{applicationId}/generate")
    public ResponseEntity<List<RepaymentScheduleResponse>> generate(
            @PathVariable Long applicationId) {

        return ResponseEntity.ok(
                repaymentService.generateSchedule(applicationId));
    }

    @GetMapping("/{applicationId}")
    public ResponseEntity<List<RepaymentScheduleResponse>> getSchedule(
            @PathVariable Long applicationId) {

        return ResponseEntity.ok(
                repaymentService.getSchedule(applicationId));
    }

    @PostMapping("/{applicationId}/{installmentNumber}/pay")
    public ResponseEntity<PaymentResponse> recordPayment(
            @PathVariable Long applicationId,
            @PathVariable Integer installmentNumber,
            @RequestBody PaymentRequest request) {

        return ResponseEntity.ok(
                paymentService.recordPayment(
                        applicationId,
                        installmentNumber,
                        request));
    }
}