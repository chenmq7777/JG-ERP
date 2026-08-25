package com.textile.erp.application;

import java.util.List;

public record BatchDeliveryRequestRecord(
        String requestNo,
        String payloadFingerprint,
        List<String> deliveryNos) {

    public BatchDeliveryRequestRecord {
        deliveryNos = List.copyOf(deliveryNos);
    }
}
