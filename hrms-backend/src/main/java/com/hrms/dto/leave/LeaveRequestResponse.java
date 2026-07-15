package com.hrms.dto.leave;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record LeaveRequestResponse(
        Long id,
        Long employeeId,
        String employeeName,
        Long leaveTypeId,
        String leaveTypeName,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal totalDays,
        String reason,
        String documentPath,
        String status,
        Long approvedById,
        String approvedByName,
        String comments,
        Instant createdAt
) {
}
