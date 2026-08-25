package com.textile.erp.infrastructure.persistence;

import com.textile.erp.domain.PartnerShareRule;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "partner_share_rules")
public class PartnerShareRuleEntity {

    @Id
    @Column(name = "partner_name", nullable = false, length = 64)
    private String partnerName;

    @Column(name = "ratio", nullable = false, precision = 10, scale = 4)
    private BigDecimal ratio;

    protected PartnerShareRuleEntity() {
    }

    static PartnerShareRuleEntity fromDomain(PartnerShareRule rule) {
        PartnerShareRuleEntity entity = new PartnerShareRuleEntity();
        entity.partnerName = rule.partnerName();
        entity.ratio = rule.ratio();
        return entity;
    }

    PartnerShareRule toDomain() {
        return new PartnerShareRule(partnerName, ratio);
    }
}
