package com.textile.erp.shared;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class DecimalSupport {

    private DecimalSupport() {
    }

    public static BigDecimal two(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal three(BigDecimal value) {
        return value.setScale(3, RoundingMode.HALF_UP);
    }

    public static BigDecimal zero() {
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }
}
