package com.hrms.dto.pms;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record AppraisalCycleRequest(
        @NotBlank(message = "Name is required") String name,
        @NotNull(message = "Start date is required") LocalDate startDate,
        @NotNull(message = "End date is required") LocalDate endDate
) {
}
