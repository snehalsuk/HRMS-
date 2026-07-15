package com.hrms.dto.payroll;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SalaryStructureResponse(
        Long id,
        Long employeeId,
        String employeeName,
        BigDecimal basicSalary,
        BigDecimal hra,
        BigDecimal specialAllowance,
        BigDecimal conveyance,
        BigDecimal providentFund,
        BigDecimal professionalTax,
        BigDecimal healthInsurance,
        LocalDate effectiveFrom,
        BigDecimal totalAllowances,
        BigDecimal totalDeductions
) {
}
