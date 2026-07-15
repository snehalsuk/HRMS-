package com.hrms.dto.analytics;

import java.math.BigDecimal;

public record PayrollCostPoint(
        String payPeriod,
        BigDecimal totalNetPay,
        long employeeCount
) {
}
