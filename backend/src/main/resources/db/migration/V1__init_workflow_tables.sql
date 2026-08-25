create table if not exists sales_orders (
    order_no varchar(64) not null primary key,
    customer_code varchar(64) not null,
    salesperson varchar(64) not null,
    status varchar(32) not null,
    lines_json longtext not null,
    delivered_quantities_json longtext not null
);

create table if not exists production_tasks (
    task_no varchar(64) not null primary key,
    sales_order_no varchar(64) not null,
    item_code varchar(64) not null,
    merchandiser varchar(64) not null,
    shortage_qty decimal(18, 2) not null,
    loss_rate decimal(10, 4) not null,
    planned_input_qty decimal(18, 2) not null,
    status varchar(32) not null,
    process_reports_json longtext not null
);

create table if not exists batch_lots (
    batch_no varchar(64) not null primary key,
    item_code varchar(64) not null,
    warehouse_code varchar(64) not null,
    unit_cost decimal(18, 2) not null
);

create table if not exists stock_ledger_entries (
    entry_no varchar(64) not null primary key,
    item_code varchar(64) not null,
    warehouse_code varchar(64) not null,
    batch_no varchar(64) not null,
    qty_change decimal(18, 2) not null,
    unit_cost decimal(18, 2) not null,
    reference_type varchar(64) not null,
    reference_no varchar(64) not null,
    created_at timestamp not null
);

create index idx_stock_ledger_batch_no on stock_ledger_entries (batch_no);
create index idx_stock_ledger_item_wh on stock_ledger_entries (item_code, warehouse_code);

create table if not exists partner_share_rules (
    partner_name varchar(64) not null primary key,
    ratio decimal(10, 4) not null
);

create table if not exists ap_vouchers (
    voucher_no varchar(64) not null primary key,
    task_no varchar(64) not null,
    category varchar(32) not null,
    vendor_name varchar(128) not null,
    accounting_date date not null,
    amount decimal(18, 2) not null,
    note varchar(255) not null
);

create table if not exists ar_invoices (
    invoice_no varchar(64) not null primary key,
    sales_order_no varchar(64) not null,
    customer_code varchar(64) not null,
    invoice_date date not null,
    amount decimal(18, 2) not null
);

create table if not exists journal_entries (
    entry_no varchar(64) not null primary key,
    accounting_date date not null,
    source_type varchar(64) not null,
    source_no varchar(64) not null,
    lines_json longtext not null
);

create table if not exists batch_inbounds (
    inbound_no varchar(64) not null primary key,
    task_no varchar(64) not null,
    warehouse_code varchar(64) not null,
    batch_no varchar(64) not null,
    item_code varchar(64) not null,
    inbound_date date not null,
    received_qty decimal(18, 2) not null,
    passed_qty decimal(18, 2) not null,
    failed_qty decimal(18, 2) not null,
    unit_cost decimal(18, 2) not null
);

create table if not exists delivery_orders (
    delivery_no varchar(64) not null primary key,
    sales_order_no varchar(64) not null,
    delivery_date date not null,
    allocations_json longtext not null,
    total_quantity decimal(18, 2) not null,
    total_revenue decimal(18, 2) not null,
    total_cost decimal(18, 2) not null,
    status varchar(32) not null
);
