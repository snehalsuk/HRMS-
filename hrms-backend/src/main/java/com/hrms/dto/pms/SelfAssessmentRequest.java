package com.hrms.dto.pms;

import jakarta.validation.constraints.NotBlank;

public record SelfAssessmentRequest(
        @NotBlank(message = "Self-assessment content is required") String selfAssessment
) {
}
