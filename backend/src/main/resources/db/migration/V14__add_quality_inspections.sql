create table if not exists quality_inspections (
    inspection_no varchar(64) not null primary key,
    task_no varchar(64) not null,
    warehouse_code varchar(64) not null,
    item_code varchar(64) not null,
    inspection_date date not null,
    received_qty decimal(18, 2) not null,
    passed_qty decimal(18, 2) not null,
    failed_qty decimal(18, 2) not null,
    inspected_by varchar(64) not null,
    status varchar(32) not null,
    constraint fk_quality_inspections_task
        foreign key (task_no) references production_tasks (task_no)
);

create index idx_quality_inspections_task_status
    on quality_inspections (task_no, status);

alter table batch_inbounds
    add column quality_inspection_no varchar(64) not null default '';

create index idx_batch_inbounds_quality_inspection_no
    on batch_inbounds (quality_inspection_no);
