package com.hrms.dto.ats;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record InterviewRequest(
        @NotNull(message = "Candidate is required") Long candidateId,
        @NotNull(message = "Interviewer is required") Long interviewerId,
        @NotNull(message = "Scheduled time is required") Instant scheduledAt,
        @NotNull(message = "Mode is required") String mode, // ONSITE, VIDEO, PHONE
        String notes
) {
}
