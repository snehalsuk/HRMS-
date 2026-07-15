package com.hrms.dto.pms;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record GoalResponse(
        Long id,
        Long employeeId,
        String employeeName,
        Long cycleId,
        String title,
        String description,
        BigDecimal weightage,
        LocalDate targetDate,
        String status,
        List<KeyResultResponse> keyResults
) {
}
