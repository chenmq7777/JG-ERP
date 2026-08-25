create table if not exists loss_reviews (
    review_no varchar(64) not null primary key,
    sales_order_no varchar(64) not null,
    reviewed_by varchar(64) not null,
    loss_rate decimal(10, 4) not null,
    total_shortage_qty decimal(18, 2) not null,
    note varchar(255) not null,
    reviewed_at datetime not null,
    constraint fk_loss_reviews_sales_order
        foreign key (sales_order_no) references sales_orders (order_no)
);

create index idx_loss_reviews_sales_order_reviewed_at
    on loss_reviews (sales_order_no, reviewed_at);

alter table production_assignments
    add column loss_review_no varchar(64) not null default '';

create index idx_production_assignments_loss_review_no
    on production_assignments (loss_review_no);
