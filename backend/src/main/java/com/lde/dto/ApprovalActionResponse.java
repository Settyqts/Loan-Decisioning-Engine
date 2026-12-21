package com.lde.dto;

import java.time.LocalDateTime;

public record ApprovalActionResponse(
        Long approvalActionId,
        Integer stageId,
        String stageName,
        Integer stageOrder,
        String requiredRole,
        String approvalStatus,
        String approverUsername,
        String comments,
        LocalDateTime actionAt
) {}