package com.textile.erp.domain;

public enum ReconciliationStatus {
    PENDING,
    PARTIALLY_RECONCILED,
    REWORK_IN_PROGRESS,
    PENDING_RECONCILIATION_AFTER_REWORK,
    RECONCILED;

    public String displayLabel() {
        return switch (this) {
            case PENDING -> "待对账";
            case PARTIALLY_RECONCILED -> "部分对账";
            case REWORK_IN_PROGRESS -> "返工中";
            case PENDING_RECONCILIATION_AFTER_REWORK -> "待重对账";
            case RECONCILED -> "已对账";
        };
    }
}
