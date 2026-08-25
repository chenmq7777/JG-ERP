create table if not exists finishing_processing_records (
    record_no varchar(64) not null primary key,
    record_date date not null,
    vendor_name varchar(128) not null,
    specification varchar(128) not null,
    color_composition varchar(128) not null,
    quantity_pieces integer not null,
    weight_kg decimal(18, 2) not null,
    unit_price decimal(18, 2) not null,
    amount decimal(18, 2) not null,
    order_no varchar(64) not null,
    note varchar(255) not null
);
