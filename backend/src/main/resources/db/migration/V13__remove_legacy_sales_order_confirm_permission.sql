delete from role_permissions
where permission_code = 'sales-order:confirm';

delete from permissions
where code = 'sales-order:confirm';
