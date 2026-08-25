create table if not exists customers (
    code varchar(32) not null primary key,
    name varchar(64) not null,
    remark varchar(255)
);

insert into customers (code, name) values ('HY', '华阳');
