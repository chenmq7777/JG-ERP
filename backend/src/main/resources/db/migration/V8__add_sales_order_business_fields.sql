alter table sales_orders
    add column order_date date null;

alter table sales_orders
    add column delivery_due_date date null;
