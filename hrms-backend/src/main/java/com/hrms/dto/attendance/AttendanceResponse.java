package com.hrms.dto.attendance;

import java.time.Instant;
import java.time.LocalDate;

public record AttendanceResponse(
        Long id,
        Long employeeId,
        String employeeName,
        LocalDate workDate,
        Instant clockIn,
        Instant clockOut,
        String status,
        Integer netMinutes,
        Integer overtimeMinutes
) {
}
