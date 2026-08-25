# 纺织外协 ERP

基于 `Java 17 + Spring Boot 3 + Vue 3 + TypeScript + Element Plus + MySQL 8 + Redis + MinIO` 的纺织外协 ERP 项目，用于覆盖销售下单、生产流转、外协加工、质检入库、出货结算和财务凭证等业务链路。

## 项目结构

- `backend/`：Spring Boot 后端，包含领域模型、应用服务、REST API、Flyway 数据迁移和集成测试
- `frontend/`：Vue 3 管理台，使用 Vite、TypeScript、Pinia、Vue Router、Element Plus
- `docs/`：项目说明、实施状态、启动说明和规划文档
- `database/`：数据库导出文件
- `docker-compose.yml`：MySQL、Redis、MinIO、后端、前端的容器化编排

## 技术栈

- 后端：`Java 17`、`Spring Boot 3.3.5`、`Spring Data JPA`、`Spring Security`、`Flyway`
- 前端：`Vue 3`、`TypeScript`、`Vite`、`Element Plus`、`Pinia`
- 数据与基础设施：`MySQL 8`、`Redis 7`、`MinIO`

## 已实现的核心范围

- 销售订单管理
- 生产需求与损耗投料
- 外协工序上报与进度流转
- 费用审核
- 质检入库
- 批次出货
- 财务凭证生成
- 利润分成报表
- 权限、角色、短信验证码和基础认证能力

## 环境要求

- `JDK 17`
- `Maven 3.9+`
- `Node.js 20+`
- `npm 10+`
- `MySQL 8`

## 本地开发启动

### 1. 准备数据库

项目默认数据库名为 `textile_erp`。基础配置见：

- [backend/src/main/resources/application.yml](/E:/ERP/textile-erp/backend/src/main/resources/application.yml)
- [backend/src/main/resources/application-local.example.yml](/E:/ERP/textile-erp/backend/src/main/resources/application-local.example.yml)

如需本地覆盖配置，请复制 `application-local.example.yml` 为 `application-local.yml`，并填入你的本地数据库账号密码。

### 2. 启动后端

```powershell
cd "E:/ERP/textile-erp/backend"
mvn spring-boot:run "-Dspring-boot.run.profiles=local"
```

说明：

- 默认基础端口是 `8080`
- 本地开发通常通过 `local` profile 覆盖到 `8081`
- 启动时会自动执行 Flyway 数据迁移

### 3. 启动前端

```powershell
cd "E:/ERP/textile-erp/frontend"
npm install
npm run dev
```

说明：

- Vite 默认端口是 `5173`
- 前端开发代理默认指向 `http://localhost:8081`

## Docker 启动

如果要拉起完整容器环境：

```powershell
cd "E:/ERP/textile-erp"
docker compose up -d
```

当前 `docker-compose.yml` 暴露端口如下：

- 前端：`5173`
- 后端：`8080`
- MySQL：`3306`
- Redis：`6379`
- MinIO API：`9000`
- MinIO Console：`9001`

## 常用命令

### 后端测试

```powershell
cd "E:/ERP/textile-erp/backend"
mvn test
```

### 核心领域轻量测试

在缺少完整 Maven 环境时，可执行：

```powershell
& "E:/ERP/textile-erp/backend/scripts/run-core-tests.ps1"
```

### 前端测试

```powershell
cd "E:/ERP/textile-erp/frontend"
npm test
```

### 前端构建

```powershell
cd "E:/ERP/textile-erp/frontend"
npm run build
```

## 数据库迁移

Flyway 迁移脚本位于：

- `backend/src/main/resources/db/migration`

新增数据库结构时，应优先通过迁移脚本维护，而不是直接手工改库。

## 文档索引

- [docs/textile-erp-前后端服务启停说明.md](/E:/ERP/textile-erp/docs/textile-erp-前后端服务启停说明.md)
- [docs/环境准备与技术架构说明.md](/E:/ERP/textile-erp/docs/环境准备与技术架构说明.md)

## SQL 导出

当前仓库中的数据库导出文件统一放在：

- `database/`

如需重新导出本地 `textile_erp` 数据库，可使用：

```powershell
mysqldump -h localhost -P 3306 -u <username> -p <database_name> > "database/<file>.sql"
```
