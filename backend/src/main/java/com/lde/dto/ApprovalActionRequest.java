package com.lde.dto;

public record ApprovalActionRequest(
        String approverUsername,
        String approverRole,
        String decision,
        String comments
) {}