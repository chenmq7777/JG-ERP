alter table sales_orders
    add column planned_by varchar(64) null;

alter table sales_orders
    add column planning_note varchar(255) null;

alter table sales_orders
    add column planned_at timestamp null;
