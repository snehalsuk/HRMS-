package com.hrms.dto.ats;

public record JobPostingResponse(
        Long id,
        String title,
        String description,
        String requirements,
        Long departmentId,
        String departmentName,
        String screeningQuestions,
        String status
) {
}
