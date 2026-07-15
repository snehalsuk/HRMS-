package com.hrms.dto.employee;

import java.time.LocalDate;

public record EmployeeResponse(
        Long id,
        String employeeCode,
        String firstName,
        String lastName,
        String fullName,
        String gender,
        LocalDate dateOfBirth,
        String phone,
        LocalDate joiningDate,
        Long departmentId,
        String departmentName,
        String designation,
        Long managerId,
        String managerName,
        String bankAccountNo,
        String bankIfsc,
        String panOrSsn,
        String employmentStatus,
        String username,
        String email,
        String role
) {
}
