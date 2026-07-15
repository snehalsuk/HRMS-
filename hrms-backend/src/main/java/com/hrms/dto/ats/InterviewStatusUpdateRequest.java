package com.hrms.dto.ats;

import jakarta.validation.constraints.NotBlank;

public record InterviewStatusUpdateRequest(
        @NotBlank(message = "Status is required") String status
) {
}
