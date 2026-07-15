package com.hrms.dto.pms;

import java.math.BigDecimal;

public record KeyResultResponse(
        Long id,
        String description,
        String metric,
        BigDecimal targetValue,
        BigDecimal currentValue
) {
}
