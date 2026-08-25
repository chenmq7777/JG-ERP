package com.textile.erp.domain;

import java.util.List;

public record ProductionPlanConfirmation(
        List<ProductionDemand> demands,
        List<ProductionTask> tasks) {
}
