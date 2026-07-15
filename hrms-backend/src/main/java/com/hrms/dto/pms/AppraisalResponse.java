package com.hrms.dto.pms;

import java.math.BigDecimal;
import java.time.Instant;

public record AppraisalResponse(
        Long id,
        Long cycleId,
        String cycleName,
        Long employeeId,
        String employeeName,
        String selfAssessment,
        Instant selfAssessmentSubmittedAt,
        String managerReview,
        BigDecimal managerScore,
        Instant managerReviewedAt,
        String hrCalibrationComments,
        BigDecimal hrScore,
        Instant hrCalibratedAt,
        String status
) {
}
