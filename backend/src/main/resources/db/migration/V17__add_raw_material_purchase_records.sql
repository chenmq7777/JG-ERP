create table if not exists raw_material_purchase_records (
    purchase_no varchar(64) not null primary key,
    purchase_date date not null,
    supplier_name varchar(128) not null,
    specification varchar(128) not null,
    quantity_pieces integer not null,
    weight_kg decimal(18, 2) not null,
    unit_price decimal(18, 2) not null,
    amount decimal(18, 2) not null,
    order_no varchar(64) not null,
    note varchar(255) not null
);
