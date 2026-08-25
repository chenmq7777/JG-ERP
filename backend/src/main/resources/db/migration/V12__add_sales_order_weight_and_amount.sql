alter table sales_orders
    add column order_weight_kg decimal(18, 2) null;

alter table sales_orders
    add column order_amount decimal(18, 2) null;
