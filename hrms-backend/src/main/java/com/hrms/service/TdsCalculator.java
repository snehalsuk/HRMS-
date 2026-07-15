package com.hrms.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Illustrative slab-based tax estimator, NOT a compliant statutory tax engine.
 * Slabs are a simplified placeholder; replace with jurisdiction-specific rules before
 * using this for real payroll.
 */
@Component
public class TdsCalculator {

    private static final BigDecimal SLAB_1_LIMIT = BigDecimal.valueOf(250_000);
    private static final BigDecimal SLAB_2_LIMIT = BigDecimal.valueOf(500_000);
    private static final BigDecimal SLAB_3_LIMIT = BigDecimal.valueOf(1_000_000);

    private static final BigDecimal SLAB_2_RATE = BigDecimal.valueOf(0.05);
    private static final BigDecimal SLAB_3_RATE = BigDecimal.valueOf(0.20);
    private static final BigDecimal SLAB_4_RATE = BigDecimal.valueOf(0.30);

    /** Returns the estimated MONTHLY TDS deduction given a MONTHLY gross salary. */
    public BigDecimal estimateMonthlyTds(BigDecimal monthlyGross) {
        BigDecimal annualGross = monthlyGross.multiply(BigDecimal.valueOf(12));
        BigDecimal annualTax = estimateAnnualTax(annualGross);
        return annualTax.divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal estimateAnnualTax(BigDecimal annualGross) {
        BigDecimal tax = BigDecimal.ZERO;

        if (annualGross.compareTo(SLAB_1_LIMIT) <= 0) {
            return tax;
        }

        BigDecimal slab2Amount = annualGross.min(SLAB_2_LIMIT).subtract(SLAB_1_LIMIT).max(BigDecimal.ZERO);
        tax = tax.add(slab2Amount.multiply(SLAB_2_RATE));

        if (annualGross.compareTo(SLAB_2_LIMIT) <= 0) {
            return round(tax);
        }

        BigDecimal slab3Amount = annualGross.min(SLAB_3_LIMIT).subtract(SLAB_2_LIMIT).max(BigDecimal.ZERO);
        tax = tax.add(slab3Amount.multiply(SLAB_3_RATE));

        if (annualGross.compareTo(SLAB_3_LIMIT) <= 0) {
            return round(tax);
        }

        BigDecimal slab4Amount = annualGross.subtract(SLAB_3_LIMIT);
        tax = tax.add(slab4Amount.multiply(SLAB_4_RATE));

        return round(tax);
    }

    private BigDecimal round(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
