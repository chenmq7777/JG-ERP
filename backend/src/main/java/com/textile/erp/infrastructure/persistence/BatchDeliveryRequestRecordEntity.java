package com.textile.erp.infrastructure.persistence;

import com.textile.erp.application.BatchDeliveryRequestRecord;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.List;

@Entity
@Table(name = "batch_delivery_request_records")
public class BatchDeliveryRequestRecordEntity {

    @Id
    @Column(name = "request_no", nullable = false, length = 64)
    private String requestNo;

    @Column(name = "payload_fingerprint", nullable = false, length = 512)
    private String payloadFingerprint;

    @Convert(converter = StringListJsonConverter.class)
    @Column(name = "delivery_nos_json", nullable = false, columnDefinition = "longtext")
    private List<String> deliveryNos;

    protected BatchDeliveryRequestRecordEntity() {
    }

    static BatchDeliveryRequestRecordEntity fromDomain(BatchDeliveryRequestRecord record) {
        BatchDeliveryRequestRecordEntity entity = new BatchDeliveryRequestRecordEntity();
        entity.requestNo = record.requestNo();
        entity.payloadFingerprint = record.payloadFingerprint();
        entity.deliveryNos = record.deliveryNos();
        return entity;
    }

    BatchDeliveryRequestRecord toDomain() {
        return new BatchDeliveryRequestRecord(
                requestNo,
                payloadFingerprint,
                deliveryNos == null ? List.of() : List.copyOf(deliveryNos));
    }
}
