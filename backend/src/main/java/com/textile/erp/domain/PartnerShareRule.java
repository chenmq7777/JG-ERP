package com.textile.erp.domain;

import java.math.BigDecimal;

public record PartnerShareRule(
        String partnerName,
        BigDecimal ratio) {
}
