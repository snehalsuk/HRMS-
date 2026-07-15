package com.hrms.dto.pms;

import jakarta.validation.constraints.NotBlank;

public record GoalStatusUpdateRequest(
        @NotBlank(message = "Status is required") String status
) {
}
