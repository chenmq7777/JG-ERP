alter table sales_orders
    add column remark varchar(255) null;

alter table sales_orders
    add column actual_delivery_date date null;
