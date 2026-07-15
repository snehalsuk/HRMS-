package com.hrms.dto.payroll;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PayrollResponse(
        Long id,
        Long employeeId,
        String employeeName,
        String payPeriod,
        BigDecimal basicSalary,
        BigDecimal allowances,
        BigDecimal deductions,
        BigDecimal tdsAmount,
        BigDecimal unpaidLeaveDays,
        BigDecimal unpaidLeaveDeduction,
        BigDecimal netPay,
        String status,
        LocalDate processedDate,
        boolean payslipAvailable
) {
}
