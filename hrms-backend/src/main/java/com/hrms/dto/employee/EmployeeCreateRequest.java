package com.hrms.dto.employee;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record EmployeeCreateRequest(
        @NotBlank(message = "Username is required")
        @Size(max = 50)
        String username,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid format")
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 8, message = "Password must be at least 8 characters")
        String password,

        @NotBlank(message = "Role is required")
        String role, // ADMIN, HR, MANAGER, EMPLOYEE

        @NotBlank(message = "First name is required")
        @Size(max = 50)
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(max = 50)
        String lastName,

        String gender,

        LocalDate dateOfBirth,

        String phone,

        @NotNull(message = "Joining date is required")
        LocalDate joiningDate,

        Long departmentId,

        String designation,

        Long managerId,

        String bankAccountNo,

        String bankIfsc,

        String panOrSsn
) {
}
