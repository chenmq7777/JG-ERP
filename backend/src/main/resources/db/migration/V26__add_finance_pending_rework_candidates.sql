create table finance_pending_rework_candidates (
    rework_no varchar(64) primary key,
    task_no varchar(64) not null,
    report_no varchar(64) not null,
    process_type varchar(32) not null,
    finishing_sub_process varchar(32),
    outsource_factory varchar(128) not null,
    batch_no varchar(64) not null,
    rework_qty decimal(18, 2) not null,
    processing_fee decimal(18, 2) not null,
    initiated_at timestamp not null,
    note varchar(255) not null
);

create index idx_finance_pending_rework_candidates_initiated_at
    on finance_pending_rework_candidates (initiated_at desc, rework_no desc);
