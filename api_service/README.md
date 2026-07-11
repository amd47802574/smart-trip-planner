# 业务 API 服务 (api_service)

Java **Spring Boot 3** 服务，端口 **9090**，JDK **17**。面向前端提供统一 REST API，负责行程持久化（MySQL），并通过 OpenFeign 调用 `ai_service` 完成 AI 相关能力。

## 功能

- **行程 CRUD**：生成、编辑、保存、列表、详情、删除（MySQL 持久化）
- **AI 代理**：行程生成/编辑、天气、导出等转发至 `ai_service`（端口 9000）
- **统一 API 前缀**：`/api/*`，供 Vue 前端 `VITE_API_BASE_URL` 对接

## 技术栈

- Spring Boot 3.2 + Spring Web
- MyBatis + MySQL 8
- Spring Cloud OpenFeign
- Jackson（`SNAKE_CASE` 序列化，与前端/Python 对齐）

## 架构位置

```text
frontend (5173/8081)
    │
    ▼
api_service (9090)  ──Feign──▶  ai_service (9000)
    │
    ▼
MySQL (3306/3307)
```

## 目录结构

```text
api_service/
├── src/main/java/com/zhilvyuntu/backend/
│   ├── controller/      # Trip、Export、Weather
│   ├── service/         # 业务编排
│   ├── client/          # Feign 调用 ai_service
│   ├── mapper/          # MyBatis
│   └── model/           # DTO 与实体
├── src/main/resources/
│   └── application.yml
├── init.sql             # MySQL 建库建表脚本
├── Dockerfile
└── pom.xml
```

## 配置

`src/main/resources/application.yml`：

| 配置项 | 说明 |
|--------|------|
| `server.port` | 服务端口，默认 `9090` |
| `spring.datasource.*` | MySQL 连接（库名 `zhilv_yuntu`） |
| `ai-service.base-url` | Python AI 服务地址，默认 `http://localhost:9000` |

环境变量（Docker 常用）：

| 变量 | 说明 |
|------|------|
| `SPRING_DATASOURCE_URL` | 覆盖数据库 JDBC URL |
| `SPRING_DATASOURCE_USERNAME` | 数据库用户名 |
| `SPRING_DATASOURCE_PASSWORD` | 数据库密码 |
| `AI_SERVICE_BASE_URL` | 覆盖 `ai-service.base-url` |

## 本地启动

**前置条件**：MySQL 已启动并执行 `init.sql`，`ai_service` 已运行在 9000 端口。

```bash
# 1. 初始化数据库（首次）
mysql -u root -p < api_service/init.sql

# 2. 按需修改 application.yml 中的数据库账号密码

# 3. 启动服务
cd api_service
mvn spring-boot:run
```

服务地址：http://127.0.0.1:9090

前端 `.env` 示例：

```env
VITE_API_BASE_URL=http://127.0.0.1:9090/api
```

## 主要接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/trip/generate` | 生成行程（转发 AI） |
| POST | `/api/trip/edit` | 编辑行程（转发 AI） |
| POST | `/api/trip/save` | 保存行程到 MySQL |
| GET | `/api/trip` | 行程列表 |
| GET | `/api/trip/{tripId}` | 行程详情 |
| DELETE | `/api/trip/{tripId}` | 删除行程 |
| GET | `/api/weather/forecast?city=` | 天气预报（转发 AI） |
| GET | `/api/export/{tripId}/markdown` | 导出 Markdown |
| GET | `/api/export/{tripId}/pdf` | 导出 PDF |

## Docker

```bash
docker build -t zhilv-java-backend ./api_service
docker run -p 9090:9090 \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://host.docker.internal:3306/zhilv_yuntu?useSSL=false\&serverTimezone=UTC \
  -e SPRING_DATASOURCE_USERNAME=root \
  -e SPRING_DATASOURCE_PASSWORD=123456 \
  -e AI_SERVICE_BASE_URL=http://host.docker.internal:9000 \
  zhilv-java-backend
```

或使用项目根目录一键编排（含 MySQL、Redis、AI 服务）：

```bash
docker compose up -d java-backend
```

## 依赖服务

| 服务 | 端口 | 是否必须 |
|------|------|----------|
| MySQL | 3306（Docker 映射 3307） | 是 |
| ai_service | 9000 | 是（生成/编辑/天气/导出） |
| Redis | 6379 | 否（缓存由 ai_service 使用） |
