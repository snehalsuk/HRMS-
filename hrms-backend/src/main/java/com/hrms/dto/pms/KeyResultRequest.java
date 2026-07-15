package com.hrms.dto.pms;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record KeyResultRequest(
        @NotBlank(message = "Description is required") String description,
        String metric,
        @NotNull(message = "Target value is required") BigDecimal targetValue,
        BigDecimal currentValue
) {
}
