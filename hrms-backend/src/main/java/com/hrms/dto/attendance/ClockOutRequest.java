package com.hrms.dto.attendance;

import java.math.BigDecimal;

public record ClockOutRequest(
        BigDecimal latitude,
        BigDecimal longitude
) {
}
