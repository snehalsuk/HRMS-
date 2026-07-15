package com.hrms.dto.leave;

import java.math.BigDecimal;

public record LeaveTypeResponse(
        Long id,
        String name,
        String code,
        String accrualType,
        BigDecimal accrualRate,
        BigDecimal annualCap,
        BigDecimal carryForwardCap,
        boolean encashmentAllowed,
        boolean requiresDocument,
        boolean active
) {
}
