create table if not exists auth_roles (
    role_code varchar(32) not null primary key,
    role_name varchar(64) not null
);

create table if not exists user_accounts (
    id bigint not null auto_increment primary key,
    phone varchar(32) not null,
    password_hash varchar(255) not null,
    display_name varchar(64),
    status varchar(32) not null,
    approved_at timestamp null,
    disabled_at timestamp null,
    created_at timestamp not null,
    last_login_at timestamp null,
    unique key uk_user_accounts_phone (phone)
);

create table if not exists user_roles (
    id bigint not null auto_increment primary key,
    user_id bigint not null,
    role_code varchar(32) not null,
    unique key uk_user_roles_user_role (user_id, role_code),
    constraint fk_user_roles_user foreign key (user_id) references user_accounts (id),
    constraint fk_user_roles_role foreign key (role_code) references auth_roles (role_code)
);

create table if not exists user_warehouse_scopes (
    id bigint not null auto_increment primary key,
    user_id bigint not null,
    warehouse_code varchar(64) not null,
    unique key uk_user_warehouse_scope (user_id, warehouse_code),
    constraint fk_user_warehouse_scope_user foreign key (user_id) references user_accounts (id)
);

create table if not exists sms_verification_codes (
    id bigint not null auto_increment primary key,
    phone varchar(32) not null,
    scene varchar(32) not null,
    code_hash varchar(128) not null,
    expires_at timestamp not null,
    sent_at timestamp not null,
    consumed_at timestamp null,
    failed_attempts int not null,
    purpose varchar(64) not null
);

create index idx_sms_codes_phone_scene on sms_verification_codes (phone, scene, sent_at);

create table if not exists auth_sessions (
    id bigint not null auto_increment primary key,
    user_id bigint not null,
    access_token_hash varchar(128) not null,
    refresh_token_hash varchar(128) not null,
    access_expires_at timestamp not null,
    refresh_expires_at timestamp not null,
    created_at timestamp not null,
    revoked_at timestamp null,
    unique key uk_auth_sessions_access_hash (access_token_hash),
    unique key uk_auth_sessions_refresh_hash (refresh_token_hash),
    constraint fk_auth_sessions_user foreign key (user_id) references user_accounts (id)
);

insert into auth_roles (role_code, role_name) values ('ADMIN', '系统管理员');
insert into auth_roles (role_code, role_name) values ('SALES', '销售');
insert into auth_roles (role_code, role_name) values ('MERCHANDISER', '跟单');
insert into auth_roles (role_code, role_name) values ('WAREHOUSE', '仓库');
insert into auth_roles (role_code, role_name) values ('FINANCE', '财务');
