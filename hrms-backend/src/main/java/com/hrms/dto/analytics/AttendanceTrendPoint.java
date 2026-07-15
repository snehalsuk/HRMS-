package com.hrms.dto.analytics;

import java.time.LocalDate;

public record AttendanceTrendPoint(
        LocalDate date,
        long present,
        long late,
        long halfDay,
        long absent
) {
}
