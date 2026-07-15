package com.hrms.dto.ats;

import jakarta.validation.constraints.NotBlank;

public record JobPostingRequest(
        @NotBlank(message = "Title is required") String title,
        @NotBlank(message = "Description is required") String description,
        String requirements,
        Long departmentId,
        String screeningQuestions,
        String status // DRAFT, OPEN, CLOSED
) {
}
