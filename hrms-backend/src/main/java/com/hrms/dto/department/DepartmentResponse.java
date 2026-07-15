package com.hrms.dto.department;

public record DepartmentResponse(
        Long id,
        String name,
        String code,
        Long managerId,
        String managerName
) {
}
