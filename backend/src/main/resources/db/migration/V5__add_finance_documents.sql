create table if not exists payment_records (
    payment_no varchar(64) not null primary key,
    vendor_name varchar(128) not null,
    related_voucher_no varchar(64) not null,
    payment_date date not null,
    amount decimal(18, 2) not null,
    note varchar(255) not null
);

create table if not exists receipt_records (
    receipt_no varchar(64) not null primary key,
    customer_code varchar(64) not null,
    related_invoice_no varchar(64) not null,
    receipt_date date not null,
    amount decimal(18, 2) not null,
    note varchar(255) not null
);

create table if not exists invoice_records (
    invoice_no varchar(64) not null primary key,
    sales_order_no varchar(64) not null,
    customer_code varchar(64) not null,
    invoice_date date not null,
    amount decimal(18, 2) not null,
    note varchar(255) not null
);

create table if not exists acceptance_records (
    acceptance_no varchar(64) not null primary key,
    customer_code varchar(64) not null,
    related_invoice_no varchar(64) not null,
    acceptance_date date not null,
    due_date date not null,
    amount decimal(18, 2) not null,
    note varchar(255) not null
);
