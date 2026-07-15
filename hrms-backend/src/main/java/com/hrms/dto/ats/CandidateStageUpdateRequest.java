package com.hrms.dto.ats;

import jakarta.validation.constraints.NotBlank;

public record CandidateStageUpdateRequest(
        @NotBlank(message = "Stage is required") String stage
) {
}
