package com.hrms.dto.analytics;

public record HeadcountByDepartmentResponse(
        String departmentName,
        long count
) {
}
