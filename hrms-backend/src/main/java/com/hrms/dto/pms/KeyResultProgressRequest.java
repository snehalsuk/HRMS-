package com.hrms.dto.pms;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record KeyResultProgressRequest(
        @NotNull(message = "Current value is required") BigDecimal currentValue
) {
}
