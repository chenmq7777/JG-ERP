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
    'BOSS',
    '老板',
    'ACTIVE',
    '系统内置老板任务下达角色',
    true,
    false,
    current_timestamp,
    current_timestamp
where not exists (
    select 1
    from auth_roles
    where role_code = 'BOSS'
);
