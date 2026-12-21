package com.lde.controller;

import com.lde.dto.ApprovalActionRequest;
import com.lde.dto.ApprovalActionResponse;
import com.lde.service.ApprovalWorkflowService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/approvals")
public class ApprovalWorkflowController {

    private final ApprovalWorkflowService workflowService;

    public ApprovalWorkflowController(
            ApprovalWorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @PostMapping("/{applicationId}/start")
    public ResponseEntity<List<ApprovalActionResponse>> startWorkflow(
            @PathVariable Long applicationId) {

        return ResponseEntity.ok(
                workflowService.startWorkflow(applicationId));
    }

    @PostMapping("/{applicationId}/action")
    public ResponseEntity<List<ApprovalActionResponse>> processAction(
            @PathVariable Long applicationId,
            @RequestBody ApprovalActionRequest request) {

        return ResponseEntity.ok(
                workflowService.processAction(applicationId, request));
    }

    @GetMapping("/{applicationId}")
    public ResponseEntity<List<ApprovalActionResponse>> getWorkflow(
            @PathVariable Long applicationId) {

        return ResponseEntity.ok(
                workflowService.getWorkflow(applicationId));
    }
}