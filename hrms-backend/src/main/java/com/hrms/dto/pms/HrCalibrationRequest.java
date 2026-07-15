package com.hrms.dto.pms;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record HrCalibrationRequest(
        @NotBlank(message = "HR calibration comments are required") String hrCalibrationComments,
        @NotNull(message = "HR score is required") BigDecimal hrScore
) {
}
