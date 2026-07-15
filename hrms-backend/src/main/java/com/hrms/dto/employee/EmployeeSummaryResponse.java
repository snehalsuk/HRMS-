package com.hrms.dto.employee;

/** Lightweight projection used for org-chart nodes and dropdown lists. */
public record EmployeeSummaryResponse(
        Long id,
        String fullName,
        String designation,
        String departmentName,
        Long managerId
) {
}
