package com.hrms.dto.analytics;

import java.math.BigDecimal;

public record LeaveUsagePoint(
        String leaveTypeName,
        BigDecimal used,
        BigDecimal allocated
) {
}
