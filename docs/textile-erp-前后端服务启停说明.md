# textile-erp 前后端服务启停说明

## 1. 文档目的

本文档说明 `E:/ERP/textile-erp` 项目当前在本机如何启动和停止前后端，并明确本地开发模式与 Docker 模式的适用范围。

本文档基于以下真实配置核对：

- [README.md](/E:/ERP/textile-erp/README.md)
- [frontend/package.json](/E:/ERP/textile-erp/frontend/package.json)
- [frontend/vite.config.ts](/E:/ERP/textile-erp/frontend/vite.config.ts)
- [backend/src/main/resources/application.yml](/E:/ERP/textile-erp/backend/src/main/resources/application.yml)
- [backend/src/main/resources/application-local.example.yml](/E:/ERP/textile-erp/backend/src/main/resources/application-local.example.yml)
- [docker-compose.yml](/E:/ERP/textile-erp/docker-compose.yml)

---

## 2. 结论速览

### 2.1 推荐方式：本地开发联调

当前最稳妥的启动方式是本地开发模式。

后端：

```powershell
cd "E:/ERP/textile-erp/backend"
mvn spring-boot:run "-Dspring-boot.run.profiles=local"
```

前端：

```powershell
cd "E:/ERP/textile-erp/frontend"
npm run dev
```

访问地址：

- 前端：`http://localhost:5173`
- 后端本地接口：`http://localhost:8081`

### 2.2 Docker 模式说明

仓库提供了 `docker-compose.yml`，但当前更适合用来拉起基础设施和容器化演示，不建议把它作为你日常开发联调的首选方式。

原因：

- 前端容器是静态 Nginx 产物，不是热更新开发模式。
- 后端容器使用 `docker` profile，但仓库当前未提供对应的 `application-docker.yml`。
- 因此 Docker 方式是否可直接完整联通，取决于运行时环境变量和镜像内默认配置，不如本地模式确定。

---

## 3. 本地开发模式

## 3.1 启动前置条件

你当前机器已经确认具备以下环境：

- `JDK 17`
- `Maven 3.9.16`
- `Node.js v24.14.0`
- `npm 11.9.0`
- `MySQL80` 服务已启动

当前项目本地联调依赖 MySQL，且后端本地 profile 读取：

- 文件：`backend/src/main/resources/application-local.yml`

注意：

- 仓库里被版本控制的是 `application-local.example.yml`
- 真正用于本地启动的是你机器上的 `application-local.yml`
- 当前你的本机已存在这个文件，因此可以直接按本地模式启动

---

## 3.2 后端如何启动

### 启动命令

```powershell
cd "E:/ERP/textile-erp/backend"
mvn spring-boot:run "-Dspring-boot.run.profiles=local"
```

### 当前本地后端配置口径

根据你机器上的 `application-local.yml`，当前本地后端使用：

- 端口：`8081`
- 数据库：`jdbc:mysql://localhost:3306/textile_erp`
- 用户：`root`

说明：

- 启动时 Flyway 会按迁移脚本自动检查并执行数据库迁移。
- 如果 `textile_erp` 数据库不存在，后端启动会失败。
- 如果数据库账号密码变了，也会直接启动失败。

### 启动成功标志

看到类似以下信息即可认为后端已启动：

```text
Tomcat started on port 8081
Started TextileErpApplication
```

### 后端停止方式

前台启动时直接按：

```powershell
Ctrl + C
```

如果 `8081` 被残留进程占用，可先查 PID：

```powershell
netstat -ano | findstr :8081
```

再结束进程：

```powershell
taskkill /PID <PID> /F
```

---

## 3.3 前端如何启动

### 首次安装依赖

```powershell
cd "E:/ERP/textile-erp/frontend"
npm install
```

### 启动命令

```powershell
cd "E:/ERP/textile-erp/frontend"
npm run dev
```

### 当前前端配置口径

根据 [vite.config.ts](/E:/ERP/textile-erp/frontend/vite.config.ts)：

- 前端端口：`5173`
- 默认开发代理：`/api -> http://localhost:8081`

这意味着：

- 你本地联调时必须先启动后端
- 如果后端没有跑在 `8081`，前端接口请求会失败

### 启动成功标志

看到类似以下输出即可：

```text
Local: http://localhost:5173/
```

### 前端停止方式

前台启动时直接按：

```powershell
Ctrl + C
```

如果 `5173` 被残留进程占用，可先查 PID：

```powershell
netstat -ano | findstr :5173
```

再结束进程：

```powershell
taskkill /PID <PID> /F
```

---

## 3.4 推荐启动顺序

建议严格按下面顺序执行：

1. 确认 MySQL 服务已启动。
2. 确认 `backend/src/main/resources/application-local.yml` 存在且数据库账号密码可用。
3. 启动后端。
4. 启动前端。
5. 浏览器访问 `http://localhost:5173`。

---

## 3.5 你现在可以直接执行的命令

### 第一步：启动后端

```powershell
cd "E:/ERP/textile-erp/backend"
mvn spring-boot:run "-Dspring-boot.run.profiles=local"
```

### 第二步：新开一个终端，启动前端

```powershell
cd "E:/ERP/textile-erp/frontend"
npm run dev
```

### 第三步：打开浏览器

访问：

```text
http://localhost:5173
```

---

## 4. Docker 模式

## 4.1 可以执行的命令

如果你只是要尝试按仓库现状拉起容器，可以执行：

```powershell
cd "E:/ERP/textile-erp"
docker compose up -d
```

停止：

```powershell
cd "E:/ERP/textile-erp"
docker compose stop
```

删除容器和网络：

```powershell
cd "E:/ERP/textile-erp"
docker compose down
```

## 4.2 当前 Docker 端口

按 `docker-compose.yml` 当前配置：

- 前端：`http://localhost:5173`
- 后端：`http://localhost:8080`
- MySQL：`3306`
- Redis：`6379`
- MinIO API：`9000`
- MinIO Console：`9001`

## 4.3 当前 Docker 模式的限制

当前有三个现实限制：

1. `frontend` 容器是构建后的静态页面，不支持 `npm run dev` 这种开发热更新。
2. `backend` 容器声明了 `SPRING_PROFILES_ACTIVE=docker`，但仓库里没有看到受版本控制的 `application-docker.yml`。
3. 因此 Docker 更适合作为“基础设施或部署预演”，不适合作为你当前的主开发方式。

结论：

- 日常开发联调，优先用本地模式。
- 要验证容器链路，再单独用 Docker。

---

## 5. 常见问题

## 5.1 后端启动失败

优先检查：

- MySQL 是否启动
- `textile_erp` 数据库是否存在
- `application-local.yml` 中的账号密码是否正确
- `8081` 端口是否被占用

## 5.2 前端页面能打开，但接口报错

优先检查：

- 后端是否真的启动在 `8081`
- 前端是否是用 `npm run dev` 启动
- 浏览器 Network 中 `/api` 请求是否连到了 `localhost:8081`

## 5.3 为什么 README 里后端默认是 8080，这里却是 8081

因为：

- 通用配置 [application.yml](/E:/ERP/textile-erp/backend/src/main/resources/application.yml) 默认端口是 `8080`
- 你本地实际联调用的是 `local` profile
- 你机器上的 `application-local.yml` 把端口覆盖成了 `8081`

因此本地开发以 `8081` 为准。

---

## 6. 当前建议

如果你现在的目标是“把项目跑起来继续开发”，直接使用本地模式，不要先折腾 Docker。

你现在应执行：

```powershell
cd "E:/ERP/textile-erp/backend"
mvn spring-boot:run "-Dspring-boot.run.profiles=local"
```

然后新开一个终端执行：

```powershell
cd "E:/ERP/textile-erp/frontend"
npm run dev
```

最后打开：

```text
http://localhost:5173
```
