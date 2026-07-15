package com.hrms.dto.attendance;

import java.math.BigDecimal;

public record ClockInRequest(
        BigDecimal latitude,
        BigDecimal longitude
) {
}
