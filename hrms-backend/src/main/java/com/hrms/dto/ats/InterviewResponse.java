package com.hrms.dto.ats;

import java.time.Instant;

public record InterviewResponse(
        Long id,
        Long candidateId,
        String candidateName,
        Long interviewerId,
        String interviewerName,
        Instant scheduledAt,
        String mode,
        String notes,
        String status
) {
}
