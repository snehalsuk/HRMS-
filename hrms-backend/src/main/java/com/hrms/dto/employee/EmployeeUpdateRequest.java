package com.hrms.dto.employee;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record EmployeeUpdateRequest(
        @NotBlank(message = "First name is required")
        @Size(max = 50)
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(max = 50)
        String lastName,

        String gender,

        LocalDate dateOfBirth,

        String phone,

        Long departmentId,

        String designation,

        Long managerId,

        String bankAccountNo,

        String bankIfsc,

        String panOrSsn,

        String employmentStatus // ACTIVE, ON_LEAVE, TERMINATED
) {
}
