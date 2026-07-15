package com.hrms.dto.leave;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record LeaveTypeRequest(
        @NotBlank(message = "Name is required") String name,
        @NotBlank(message = "Code is required") String code,
        @NotBlank(message = "Accrual type is required") String accrualType, // NONE, MONTHLY, ANNUAL
        @NotNull(message = "Accrual rate is required") BigDecimal accrualRate,
        @NotNull(message = "Annual cap is required") BigDecimal annualCap,
        BigDecimal carryForwardCap,
        boolean encashmentAllowed,
        boolean requiresDocument,
        boolean active
) {
}
