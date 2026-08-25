create table batch_delivery_request_records (
    request_no varchar(64) not null primary key,
    payload_fingerprint varchar(512) not null,
    delivery_nos_json longtext not null
);
