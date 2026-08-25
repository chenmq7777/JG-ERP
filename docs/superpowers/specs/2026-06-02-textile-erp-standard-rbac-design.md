# textile-erp 标准 RBAC 轻量版设计方案

日期：2026-06-02  
范围：`backend` 与 `frontend` 的认证授权、侧边栏、路由守卫、按钮权限、权限管理页  
目标：将当前“固定角色 + 代码硬编码规则”的权限实现，重构为标准 RBAC 轻量版，支持管理员新建角色，并为不同角色自定义分配 permission，同时驱动侧边栏、路由、按钮和 API 鉴权。

## 1. 背景

当前项目已经具备手机号登录、待审核注册、固定角色和基础访问控制，但现状更接近“角色枚举校验”，不是标准 RBAC：

1. 后端权限判断以固定枚举角色为核心，权限规则分散在业务代码里。
2. 前端侧边栏和路由是硬编码的，管理员不能真正配置角色能力。
3. 角色是固定集合，管理员不能新增角色。
4. 没有统一的 permission 资源中心，菜单、路由、按钮、API 不能共用一套权限模型。

当前实现适合一期快速交付，但不适合后续做：

1. 权限管理后台。
2. 角色自定义配置。
3. 权限驱动的侧边栏和前端按钮显隐。
4. 未来进一步扩展到数据权限。

## 2. 设计目标

本次设计目标如下：

1. 建立标准 RBAC 轻量版模型：`user + role + permission + user_role + role_permission`。
2. 管理员可以新建角色、编辑角色、禁用角色，并为角色分配权限。
3. 统一 `permission` 表，权限类型至少支持 `MENU / ROUTE / BUTTON / API`。
4. 前端侧边栏、路由守卫、页面按钮全部改为 permission 驱动。
5. 后端接口鉴权改为基于 permission code，而不是基于固定角色写死判断。
6. 保持当前手机号注册登录、双 token、审核流不被推翻。
7. 为未来数据权限扩展保留演进空间，但本轮不实现数据权限。

## 3. 非目标

本次明确不做以下内容：

1. 不实现数据权限范围模型。
2. 不实现任意动态菜单页面组件配置。
3. 不实现组织树、部门树、多租户。
4. 不引入通用策略引擎或 Casbin 级别复杂授权框架。
5. 不把所有业务资源完全开放给管理员动态创建。

## 4. 参考方向

本设计参考以下 GitHub 项目的成熟做法，并结合 `textile-erp` 当前复杂度做裁剪：

1. `RuoYi-Vue`
   参考点：角色管理、菜单权限分配、按钮权限标识、后台资源树。
   链接：[RuoYi-Vue](https://github.com/yangzongzhuan/RuoYi-Vue)
2. `vue-element-admin`
   参考点：动态路由、侧边栏权限、按钮级权限控制。
   链接：[vue-element-admin](https://github.com/PanJiaChen/vue-element-admin)
3. `eladmin`
   参考点：RBAC + 动态路由 + 权限管理后台。
   链接：[eladmin](https://github.com/elunez/eladmin)

本项目最终采用的是“标准 RBAC 轻量版”，不是通用 IAM 平台。

## 5. 方案结论

经过需求收敛，确定采用以下方案：

1. 采用标准 RBAC 轻量版。
2. 使用统一 `permission` 表。
3. 菜单、路由、按钮、API 都是 permission 资源。
4. permission 资源由代码预置，不由管理员自由创建。
5. 管理员可以新建角色，并给角色自定义分配 permission。
6. 用户支持多角色，权限取并集。
7. `ADMIN` 是内置超级管理员，天然拥有全部权限。
8. 当前不做数据权限，但后续可在此模型上扩展。

## 6. 总体架构

### 6.1 核心关系

最终核心关系如下：

1. `User`
   账户主体，承载手机号、密码、状态、显示名等信息。
2. `Role`
   业务角色，管理员可创建和管理。
3. `Permission`
   系统权限资源，统一建模。
4. `UserRole`
   用户与角色的多对多关系。
5. `RolePermission`
   角色与权限的多对多关系。

权限计算逻辑：

1. 用户登录。
2. 后端根据用户关联的全部角色查询 permission。
3. 合并为当前用户权限集合。
4. 前端用该 permission 集合裁剪菜单、路由和按钮。
5. 后端用同一 permission 集合做 API 最终鉴权。

### 6.2 当前项目中的分层建议

建议将现有认证授权代码重构为三个逻辑层：

1. `auth`
   负责注册、登录、刷新、登出、当前用户信息。
2. `rbac`
   负责角色、权限、角色授权、用户角色分配。
3. `authorization`
   负责请求权限计算与 permission 校验。

这样可以避免把登录逻辑、角色管理和业务接口鉴权继续混在一起。

## 7. 数据模型

### 7.1 保留的现有表

以下表保留并继续使用：

1. `user_accounts`
2. `sms_verification_codes`
3. `auth_sessions`

其中 `user_accounts` 继续作为用户主体表。

### 7.2 新增或重构的 RBAC 表

建议新增以下标准 RBAC 表：

#### `roles`

字段建议：

1. `id bigint primary key`
2. `code varchar(64) unique not null`
3. `name varchar(64) not null`
4. `description varchar(255) null`
5. `status varchar(32) not null`
6. `is_system boolean not null default false`
7. `is_super_admin_role boolean not null default false`
8. `created_at timestamp not null`
9. `updated_at timestamp not null`

设计说明：

1. `code` 用于内部唯一标识。
2. `name` 用于页面展示。
3. `is_system` 用于标记系统内置角色。
4. `is_super_admin_role` 用于标记超级管理员角色。

#### `permissions`

字段建议：

1. `id bigint primary key`
2. `code varchar(128) unique not null`
3. `name varchar(128) not null`
4. `type varchar(32) not null`
5. `module varchar(64) not null`
6. `parent_id bigint null`
7. `route_path varchar(255) null`
8. `component_key varchar(128) null`
9. `icon varchar(64) null`
10. `api_method varchar(16) null`
11. `api_pattern varchar(255) null`
12. `sort int not null default 0`
13. `visible boolean not null default true`
14. `enabled boolean not null default true`
15. `is_system boolean not null default true`
16. `created_at timestamp not null`
17. `updated_at timestamp not null`

设计说明：

1. 一张表承载所有权限资源。
2. `type` 固定为 `MENU / ROUTE / BUTTON / API`。
3. `module` 用于按模块分组。
4. `parent_id` 用于组织菜单树和资源树。
5. `route_path`、`component_key` 用于前端资源映射。
6. `api_method`、`api_pattern` 用于后端接口资源映射。

#### `user_roles`

字段建议：

1. `id bigint primary key`
2. `user_id bigint not null`
3. `role_id bigint not null`
4. `unique(user_id, role_id)`

#### `role_permissions`

字段建议：

1. `id bigint primary key`
2. `role_id bigint not null`
3. `permission_id bigint not null`
4. `unique(role_id, permission_id)`

### 7.3 用户模型

用户主体继续保留在 `user_accounts`，字段含义不变：

1. 手机号作为唯一登录账号。
2. 密码用 BCrypt 哈希。
3. 审核状态继续支持 `PENDING_REVIEW / ACTIVE / DISABLED / REJECTED`。
4. 审核通过后才允许登录。

本次设计不再把“角色集合”直接嵌在账户模型里，而是通过 `user_roles` 关联查询。

## 8. 权限资源模型

### 8.1 权限类型

统一 permission 资源分为四类：

1. `MENU`
   决定左侧侧边栏是否展示。
2. `ROUTE`
   决定前端路由是否允许进入。
3. `BUTTON`
   决定页面内操作按钮是否展示或启用。
4. `API`
   决定后端接口是否允许调用。

### 8.2 权限编码规范

permission code 采用统一可读编码：

1. `dashboard:menu`
2. `dashboard:route`
3. `sales-order:list`
4. `sales-order:create`
5. `sales-order:confirm`
6. `inventory:inbound`
7. `account:role:assign`

规范建议：

1. 统一使用小写英文和短横线。
2. 模块名与业务域一致。
3. 行为名表达清晰且稳定。
4. 前后端都消费同一份 code，不维护两套命名。

### 8.3 资源树组织方式

建议按模块组织 permission 树：

1. 仪表盘
2. 销售订单
3. 生产跟单
4. 仓库质检
5. 财务利润
6. 用户管理
7. 角色管理
8. 权限查看

每个模块下再分不同类型资源。

## 9. 内置资源预置机制

### 9.1 总体策略

permission 资源不由管理员自由新增，而是由系统代码预置并同步到数据库。

建议新增内置资源注册器，例如：

1. `BuiltInPermissions`
2. `PermissionBootstrapService`

### 9.2 同步规则

应用启动时执行幂等同步：

1. 按 `code` 查找是否存在。
2. 不存在则插入。
3. 存在则更新展示字段，如 `name`、`sort`、`icon`、`enabled`。
4. 不覆盖 `role_permissions` 关系。
5. 不允许物理删除内置 permission。

### 9.3 内置超级管理员

系统内置一个 `ADMIN` 超级管理员角色，规则如下：

1. `ADMIN` 是系统角色。
2. `ADMIN` 默认拥有全部 permission。
3. 后台授权页可显示其权限，但不要求逐条勾选。
4. 系统应保护“至少保留一个超级管理员用户”。

## 10. 后端授权机制

### 10.1 当前用户对象

登录后，后端应构造新的当前用户视图对象，至少包含：

1. `id`
2. `phone`
3. `displayName`
4. `status`
5. `roleCodes`
6. `permissionCodes`

如果用户拥有多个角色，permission 取并集。

### 10.2 请求鉴权

当前控制器里的角色硬编码校验需要逐步替换为 permission 校验。

现状：

1. `requireAnyRole(ADMIN, SALES)`
2. `requireAnyRole(ADMIN, WAREHOUSE)`

目标：

1. `requirePermission("sales-order:create")`
2. `requirePermission("inventory:opening-batch:create")`

### 10.3 鉴权实现建议

建议保留 Spring Security 的 token 过滤链，但将业务鉴权收敛到统一服务：

1. `authenticateAccessToken`
   负责拿到当前用户的角色和 permission
2. `AuthorizationServiceV2`
   提供：
   - `currentUser()`
   - `hasPermission(code)`
   - `requirePermission(code)`
   - `requireAnyPermission(codes...)`

### 10.4 ADMIN 特殊规则

若当前用户含有超级管理员角色，则：

1. 直接视为拥有全部 permission。
2. 不需要逐条从 `role_permissions` 计算。
3. 后端 permission 校验统一放行。

## 11. 管理后台能力

### 11.1 角色管理页

管理员可以：

1. 新建角色
2. 编辑角色
3. 禁用角色
4. 查看角色详情
5. 查看角色下绑定的用户数和权限数

管理员不能：

1. 删除系统保留超级管理员角色
2. 将超级管理员角色配置成无效状态而导致系统失控

### 11.2 角色授权页

管理员可以对角色分配 permission。

页面形态建议：

1. 左侧角色列表
2. 右侧权限树
3. 权限树按模块分组
4. 模块下展示 `MENU / ROUTE / BUTTON / API`

### 11.3 用户角色分配

在用户管理中：

1. 审核通过时分配一个或多个角色
2. 后续支持调整用户角色
3. 权限不直接分配给用户，保持标准 RBAC

## 12. 前端权限驱动设计

### 12.1 前端状态结构

登录后前端用户态建议至少包含：

1. `user`
2. `roles`
3. `permissions`
4. `isSuperAdmin`

### 12.2 菜单驱动

当前 [App.vue](E:/ERP/textile-erp/frontend/src/App.vue) 中的硬编码菜单需要重构。

建议保留一份前端资源注册表：

1. 菜单项 `label`
2. 目标 `path`
3. 所需 `permissionCode`
4. 所属模块和排序

侧边栏生成规则：

1. 仅展示拥有对应 `MENU` permission 的菜单项
2. 没有权限的菜单直接隐藏
3. 超级管理员显示全部菜单

### 12.3 路由守卫

当前路由元数据里用的是 `roles`，应改为 `permissionCodes`。

路由校验规则：

1. 未登录跳登录页
2. 已登录但缺少 route permission，跳到首页或无权限页
3. 超级管理员全部放行

### 12.4 按钮权限

页面内按钮统一使用权限判断函数控制显隐：

1. `hasPermission(code)`
2. `hasAnyPermission(codes)`
3. `hasAllPermissions(codes)`

例如：

1. “新增订单”按钮依赖 `sales-order:create`
2. “审核通过”按钮依赖 `account:user:approve`
3. “禁用角色”按钮依赖 `role:disable`

## 13. 迁移策略

### 13.1 迁移原则

本次迁移遵循：

1. 先增量引入新模型。
2. 后平滑切换鉴权逻辑。
3. 最后移除旧的角色硬编码依赖。

### 13.2 推荐顺序

1. 新增 RBAC 表结构迁移
2. 预置系统 permission 资源
3. 新增角色管理、角色授权、用户角色分配 API
4. 登录返回中加入 permission 集合
5. 前端切换到 permission 驱动菜单与路由
6. 后端逐个接口从角色校验切到 permission 校验
7. 清理旧的固定角色授权逻辑

### 13.3 与当前代码的关系

重点重构点包括：

后端：

1. `AuthRole`
2. `AuthenticatedUser`
3. `AuthorizationService`
4. `AdminUserService`
5. `WorkflowController`

前端：

1. `App.vue`
2. `router/index.ts`
3. `auth/access.ts`
4. `stores/auth.ts`
5. `views/UserAccountsView.vue`

## 14. 测试策略

### 14.1 后端测试

至少覆盖以下场景：

1. 管理员创建角色成功
2. 管理员给角色分配 permission 成功
3. 用户分配多个角色后 permission 取并集
4. 非超级管理员缺少 API permission 时被拒绝
5. 超级管理员默认放行
6. 禁用角色或取消角色分配后 permission 立即失效

### 14.2 前端测试

至少覆盖以下场景：

1. 登录后根据 permission 展示正确菜单
2. 无 route permission 时路由被拦截
3. 无 button permission 时按钮不展示
4. 多角色用户显示并集菜单
5. 超级管理员显示全部菜单

### 14.3 冒烟验收

验收标准：

1. 管理员能新建业务角色
2. 管理员能给角色分配不同 permission
3. 不同角色登录后侧边栏不同
4. 不同角色进入同一页面时按钮权限不同
5. 没有 API permission 的请求后端会拒绝

## 15. 风险与约束

### 15.1 风险

1. 当前项目里角色和页面结构都写死在前后端，迁移时改动面较大。
2. 现有部分业务接口是“角色 + 数据范围”混合校验，迁移时需要拆清楚。
3. 如果 permission code 命名不稳，后续会出现前后端映射混乱。

### 15.2 当前约束

1. 资源由代码预置，不允许管理员任意创建权限资源。
2. 本轮不做数据权限。
3. 本轮不做组织树。
4. 本轮不做通用策略引擎。

## 16. 后续扩展方向

当需要扩展到数据权限时，可在本方案上继续增加：

1. `role_data_scopes`
2. `user_data_scopes`
3. `data_scope_type`
4. `data_scope_config`

扩展目标是：

1. 先保持 RBAC 主干不变
2. 再在 role 或 permission 旁边叠加数据范围规则

这样不会推翻本次设计。

## 17. 结论

本次最终确定方案为：

1. 采用标准 RBAC 轻量版
2. 用户支持多角色
3. 管理员可新建角色
4. 角色通过统一 `permission` 表分配能力
5. permission 统一承载 `MENU / ROUTE / BUTTON / API`
6. 资源由代码预置，管理员只负责分配
7. `ADMIN` 为超级管理员，默认全权限
8. 当前不实现数据权限，但为后续扩展保留演进空间

这套设计既能满足当前“侧边栏、路由、按钮、权限管理”的标准化目标，又能在不引入过度复杂度的前提下，为项目后续演进打下稳定基础。
