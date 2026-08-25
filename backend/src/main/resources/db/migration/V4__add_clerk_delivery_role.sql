insert into auth_roles (
    role_code,
    role_name,
    status,
    description,
    is_system,
    is_super_admin_role,
    created_at,
    updated_at
)
select
    'CLERK',
    '理单员',
    'ACTIVE',
    '系统内置理单员角色',
    true,
    false,
    current_timestamp,
    current_timestamp
where not exists (
    select 1
    from auth_roles
    where role_code = 'CLERK'
);

delete from role_permissions
where role_code = 'WAREHOUSE'
  and permission_code = 'delivery-order:create';
