# 知识库上传服务 (knowledge_service)

Spring Boot 3 + JSP，端口 **9091**，JDK **17**。

## 功能

- 上传 Markdown 攻略（`POST /api/knowledge/upload`）
- 按城市删除用户上传攻略（`DELETE /api/knowledge/{city}`）
- 触发 Python 全量向量重建（`POST /api/knowledge/rebuild`）
- JSP 管理页面：`http://localhost:9091/`

## 配置

`src/main/resources/application.yml`：

| 配置项 | 说明 |
|--------|------|
| `knowledge.user-data-dir` | 用户上传持久化目录，默认 `../ai_service/user_data` |
| `knowledge.builtin-data-dir` | 内置攻略目录，默认 `../ai_service/data` |
| `knowledge.python-backend-url` | Python AI 服务地址，默认 `http://localhost:9000` |

## 本地启动

```bash
cd knowledge_service
mvn spring-boot:run
```

需先启动 Python 后端（9000 端口），上传后才会写入 Chroma。

## Docker

```bash
docker build -t zhilv-knowledge-service ./knowledge_service
docker run -p 9091:9091 \
  -v $(pwd)/ai_service/user_data:/data/user_data \
  -e KNOWLEDGE_USER_DATA_DIR=/data/user_data \
  -e KNOWLEDGE_PYTHON_BACKEND_URL=http://python-backend:9000 \
  zhilv-knowledge-service
```
