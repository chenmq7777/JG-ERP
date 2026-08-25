alter table auth_roles
    add column status varchar(32) not null default 'ACTIVE';

alter table auth_roles
    add column description varchar(255) not null default '';

alter table auth_roles
    add column is_system boolean not null default false;

alter table auth_roles
    add column is_super_admin_role boolean not null default false;

alter table auth_roles
    add column created_at timestamp not null default current_timestamp;

alter table auth_roles
    add column updated_at timestamp not null default current_timestamp;

update auth_roles
set status = 'ACTIVE'
where status is null or trim(status) = '';

update auth_roles
set description = case role_code
    when 'ADMIN' then '系统内置超级管理员角色'
    when 'SALES' then '系统内置销售角色'
    when 'MERCHANDISER' then '系统内置跟单角色'
    when 'WAREHOUSE' then '系统内置仓库角色'
    when 'FINANCE' then '系统内置财务角色'
    else concat('系统角色-', role_name)
end
where description is null or trim(description) = '';

update auth_roles
set is_system = true
where role_code in ('ADMIN', 'SALES', 'MERCHANDISER', 'WAREHOUSE', 'FINANCE');

update auth_roles
set is_super_admin_role = true
where role_code = 'ADMIN';

update auth_roles
set created_at = current_timestamp
where created_at is null;

update auth_roles
set updated_at = current_timestamp
where updated_at is null;

create table permissions (
    id bigint not null auto_increment primary key,
    code varchar(128) not null,
    permission_name varchar(128) not null,
    permission_type varchar(32) not null,
    module varchar(64) not null,
    parent_code varchar(128) null,
    route_path varchar(255) null,
    component_key varchar(128) null,
    icon varchar(64) null,
    api_method varchar(16) null,
    api_pattern varchar(255) null,
    sort int not null default 0,
    visible boolean not null default true,
    enabled boolean not null default true,
    is_system boolean not null default false,
    description varchar(255) not null,
    status varchar(32) not null,
    created_at timestamp not null,
    updated_at timestamp not null,
    unique key uk_permissions_code (code),
    constraint fk_permissions_parent foreign key (parent_code) references permissions (code)
);

create table role_permissions (
    id bigint not null auto_increment primary key,
    role_code varchar(32) not null,
    permission_code varchar(128) not null,
    unique key uk_role_permissions_role_permission (role_code, permission_code),
    constraint fk_role_permissions_role foreign key (role_code) references auth_roles (role_code),
    constraint fk_role_permissions_permission foreign key (permission_code) references permissions (code)
);

create index idx_role_permissions_role_code on role_permissions (role_code);
create index idx_role_permissions_permission_code on role_permissions (permission_code);
