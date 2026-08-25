create table if not exists dyeing_processing_records (
    record_no varchar(64) not null primary key,
    record_date date not null,
    vendor_name varchar(128) not null,
    fabric_name varchar(128) not null,
    color_with_style_no varchar(128) not null,
    package_count integer not null,
    weight_kg decimal(18, 2) not null,
    unit_price decimal(18, 2) not null,
    amount decimal(18, 2) not null,
    order_no varchar(64) not null,
    note varchar(255) not null
);
