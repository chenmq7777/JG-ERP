create table if not exists production_assignments (
    assignment_no varchar(64) not null primary key,
    sales_order_no varchar(64) not null,
    instruction_sheet_no varchar(64) not null,
    embryo_detail_no varchar(64) not null,
    issued_by varchar(64) not null,
    merchandiser varchar(64) not null,
    loss_rate decimal(10, 4) not null,
    total_shortage_qty decimal(18, 2) not null,
    total_planned_input_qty decimal(18, 2) not null,
    note varchar(255) not null,
    issued_at timestamp not null,
    constraint fk_production_assignments_sales_order
        foreign key (sales_order_no) references sales_orders (order_no)
);

create index idx_production_assignments_sales_order_no
    on production_assignments (sales_order_no);
