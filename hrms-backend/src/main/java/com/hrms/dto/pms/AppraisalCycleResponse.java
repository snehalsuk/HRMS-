package com.hrms.dto.pms;

import java.time.LocalDate;

public record AppraisalCycleResponse(
        Long id,
        String name,
        LocalDate startDate,
        LocalDate endDate,
        String status
) {
}
