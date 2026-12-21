package com.lde.controller;

import com.lde.dto.DecisionResponse;
import com.lde.entity.DecisionEvaluation;
import com.lde.service.EligibilityEvaluationService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/decisions")
public class DecisionController {

    private final EligibilityEvaluationService evaluationService;

    public DecisionController(
            EligibilityEvaluationService evaluationService) {
        this.evaluationService = evaluationService;
    }

    @PostMapping("/{applicationId}/evaluate")
    public ResponseEntity<DecisionResponse> evaluate(
            @PathVariable Long applicationId) {

        DecisionEvaluation decision =
                evaluationService.evaluate(applicationId);

        DecisionResponse response = new DecisionResponse(
                decision.getEvaluationId(),
                decision.getLoanApplication().getLoanApplicationId(),
                decision.getIsEligible(),
                decision.getRiskCategory(),
                decision.getFoirRatio(),
                decision.getLoanToMonthlyIncomeRatio(),
                decision.getDecisionReason(),
                decision.getEvaluatedAt()
        );

        return ResponseEntity.ok(response);
    }
}