create table rework_settlement_records (
    settlement_no varchar(64) not null primary key,
    rework_no varchar(64) not null unique,
    task_no varchar(64) not null,
    report_no varchar(64) not null,
    process_type varchar(32) not null,
    finishing_sub_process varchar(32) null,
    outsource_factory varchar(128) not null,
    batch_no varchar(64) not null,
    rework_qty decimal(18, 2) not null,
    processing_fee decimal(18, 2) not null,
    settlement_date date not null,
    settled_by varchar(128) not null,
    note varchar(255) not null
);
