package com.hrms.dto.pms;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ManagerReviewRequest(
        @NotBlank(message = "Manager review content is required") String managerReview,
        @NotNull(message = "Manager score is required") BigDecimal managerScore
) {
}
