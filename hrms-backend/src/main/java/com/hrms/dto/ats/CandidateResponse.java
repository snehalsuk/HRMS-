package com.hrms.dto.ats;

public record CandidateResponse(
        Long id,
        Long jobPostingId,
        String jobPostingTitle,
        String fullName,
        String email,
        String phone,
        String resumePath,
        String source,
        String notes,
        String stage
) {
}
