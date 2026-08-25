create table if not exists invoice_receipt_records (
    receipt_no varchar(64) not null primary key,
    vendor_name varchar(128) not null,
    related_voucher_no varchar(64) not null,
    receipt_date date not null,
    amount decimal(18, 2) not null,
    note varchar(255) not null
);
