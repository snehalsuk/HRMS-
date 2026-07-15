package com.hrms.dto.leave;

import java.math.BigDecimal;

public record LeaveBalanceResponse(
        Long id,
        Long leaveTypeId,
        String leaveTypeName,
        String leaveTypeCode,
        int year,
        BigDecimal allocated,
        BigDecimal used,
        BigDecimal carriedForward,
        BigDecimal available
) {
}
