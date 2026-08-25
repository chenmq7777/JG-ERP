create table if not exists sales_order_items (
    id bigint not null auto_increment primary key,
    order_no varchar(64) not null,
    style_no varchar(64) not null,
    fabric_type varchar(64),
    yarn_spec varchar(64),
    process varchar(64),
    product_name varchar(128),
    sort_order int not null default 0,
    constraint fk_sales_order_items_order foreign key (order_no) references sales_orders (order_no)
);

create table if not exists sales_order_colors (
    id bigint not null auto_increment primary key,
    item_id bigint not null,
    item_code varchar(64) not null,
    color_name varchar(64),
    color_code varchar(64),
    ordered_qty decimal(18,2) not null,
    unit_price decimal(18,2) not null,
    dyeing_cost_total decimal(18,2) not null default 0,
    sort_order int not null default 0,
    constraint fk_sales_order_colors_item foreign key (item_id) references sales_order_items (id)
);
