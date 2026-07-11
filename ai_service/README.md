# AI 服务 (ai_service)

Python **FastAPI** 服务，端口 **9000**，负责行程智能生成、RAG 检索、地图/天气增强与文档导出。

前端与 `api_service` 不直接依赖本服务；`api_service` 通过 HTTP 调用本服务完成 AI 能力，`knowledge_service` 在上传攻略后也会调用本服务写入向量库。

## 功能

- **行程生成 / 编辑**：LangChain + 大模型生成结构化 itinerary，并结合 RAG 攻略上下文
- **地图增强**：高德 Web 服务补充 POI、路线、景点图片
- **天气预报**：按城市返回多日预报
- **文档导出**：Markdown / PDF
- **知识库向量**：ChromaDB 入库、按城市增量更新、全量重建
- **本地缓存**：Redis 可选（天气、地图、RAG 检索结果）

## 技术栈

- FastAPI + Uvicorn + Pydantic + SQLAlchemy
- LangChain + DashScope（`qwen-max` 等）
- ChromaDB + SQLite
- Redis（可选）、HTTPX

## 目录结构

```text
ai_service/
├── app/
│   ├── api/routes/      # trip、export、weather、knowledge 路由
│   ├── agents/          # LLM 行程生成、RAG Query Rewrite
│   ├── rag/             # 向量入库与检索
│   ├── services/        # 行程编排、地图、天气、缓存、导出、存储
│   └── models/          # Pydantic 模型与数据库表
├── data/                # 内置 Markdown 攻略
├── user_data/           # 用户上传攻略（与 data 分离）
├── db/                  # SQLite + ChromaDB（运行时生成）
├── scripts/             # 数据入库、RAG 评估、联调脚本
├── tests/               # pytest
├── .env.example
├── Dockerfile
└── requirements.txt
```

## 配置

复制 `.env.example` 为 `.env` 并填写密钥：

| 变量 | 说明 |
|------|------|
| `LLM_API_KEY` | 大模型 API Key（如 DashScope） |
| `LLM_MODEL` | 模型名，默认 `qwen-max` |
| `LLM_BASE_URL` | OpenAI 兼容接口地址 |
| `CHROMA_DB_DIR` | 向量库目录，默认 `db/chroma_db` |
| `EMBEDDING_MODEL` | 嵌入模型，默认 `text-embedding-v4` |
| `AMAP_API_KEY` | 高德地图 Web 服务 Key |
| `ENABLE_AMAP_ENRICHMENT` | 是否启用地图 enrich |
| `REDIS_ENABLED` | 是否启用 Redis 缓存 |

## 本地启动

Docker 部署时依赖在 `Dockerfile` 构建阶段安装（见下方 **Docker** 小节）。本地 Python 调试需先创建并激活虚拟环境，再在虚拟环境中安装依赖：

```bash
cd ai_service
python -m venv .venv
# Windows: .venv\Scripts\activate
# Linux/macOS: source .venv/bin/activate

pip install -r requirements.txt
cp .env.example .env   # 编辑 .env 填入真实 Key

# 首次使用需初始化向量库
python scripts/ingest_data.py

uvicorn app.api.main:app --host 0.0.0.0 --port 9000
```

- 根路径：http://127.0.0.1:9000/
- Swagger 文档：http://127.0.0.1:9000/docs
- 健康检查：http://127.0.0.1:9000/health

## 主要接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/health` | 健康检查 |
| POST | `/trip/generate` | 生成行程 |
| POST | `/trip/edit` | 编辑单日行程 |
| POST | `/trip/save` | 保存到 SQLite |
| GET | `/trip` | 已保存行程列表 |
| GET | `/trip/{trip_id}` | 行程详情 |
| DELETE | `/trip/{trip_id}` | 删除行程 |
| GET | `/weather/forecast?city=` | 天气预报 |
| GET | `/export/{trip_id}/markdown` | 导出 Markdown |
| GET | `/export/{trip_id}/pdf` | 导出 PDF |
| POST | `/api/knowledge/ingest` | 按城市增量入库 |
| POST | `/api/knowledge/rebuild` | 全量重建向量库 |
| DELETE | `/api/knowledge/{city}` | 删除城市向量 |
| GET | `/api/knowledge/cities` | 支持的城市列表 |

## 测试

```bash
cd ai_service
pytest tests/
```

## Docker

```bash
docker build -t zhilv-python-backend ./ai_service
docker run -p 9000:9000 \
  -v $(pwd)/ai_service/db:/app/db \
  -v $(pwd)/ai_service/.env:/app/.env \
  zhilv-python-backend
```

或使用项目根目录一键编排：

```bash
docker compose up -d python-backend
```

## 依赖服务

| 服务 | 是否必须 | 说明 |
|------|----------|------|
| 大模型 API | 是 | 行程生成 |
| ChromaDB | 是 | 本地目录持久化，无需单独部署 |
| Redis | 否 | 开启 `REDIS_ENABLED=true` 时使用 |
| 高德地图 API | 否 | 地图 enrich 时需要 |
