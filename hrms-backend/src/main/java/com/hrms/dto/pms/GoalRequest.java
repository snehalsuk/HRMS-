package com.hrms.dto.pms;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record GoalRequest(
        @NotBlank(message = "Title is required") String title,
        String description,
        BigDecimal weightage,
        LocalDate targetDate,
        Long cycleId,
        @Valid List<KeyResultRequest> keyResults
) {
}
