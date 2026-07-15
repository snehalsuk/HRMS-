package com.hrms.dto.pms;

import java.time.Instant;

public record FeedbackResponse(
        Long id,
        Long fromEmployeeId,
        String fromEmployeeName,
        Long toEmployeeId,
        String toEmployeeName,
        String type,
        String message,
        Instant createdAt
) {
}
