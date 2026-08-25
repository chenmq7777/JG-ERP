package com.textile.erp.domain;

import java.util.List;

public record ProductionAssignmentIssueResult(
        ProductionAssignment assignment,
        List<ProductionDemand> demands,
        List<ProductionTask> tasks) {
}
