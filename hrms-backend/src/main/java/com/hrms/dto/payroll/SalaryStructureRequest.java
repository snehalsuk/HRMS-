package com.hrms.dto.payroll;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SalaryStructureRequest(
        @NotNull(message = "Basic salary is required") BigDecimal basicSalary,
        BigDecimal hra,
        BigDecimal specialAllowance,
        BigDecimal conveyance,
        BigDecimal providentFund,
        BigDecimal professionalTax,
        BigDecimal healthInsurance,
        @NotNull(message = "Effective-from date is required") LocalDate effectiveFrom
) {
}
