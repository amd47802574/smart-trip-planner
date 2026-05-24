try:
    __import__('pysqlite3')
    import sys
    sys.modules['sqlite3'] = sys.modules.pop('pysqlite3')
except ImportError:
    pass

from contextlib import asynccontextmanager

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

import logging

from app.logging_config import configure_logging
from app.rag.vector_db import _build_embeddings, get_embeddings_error
from app.services.cache_service import log_cache_status

logger = logging.getLogger(__name__)
from app.api.routes.export import router as export_router
from app.api.routes.knowledge import router as knowledge_router
from app.api.routes.trip import router as trip_router
from app.api.routes.weather import router as weather_router


@asynccontextmanager
async def lifespan(_: FastAPI):
    configure_logging()
    log_cache_status()
    if _build_embeddings() is None:
        logger.warning("RAG embedding 未就绪: %s", get_embeddings_error())
    else:
        logger.info("RAG embedding 已就绪")
    yield


app = FastAPI(
    title="Smart Trip Planner Backend",
    description="MVP backend for the intelligent travel assistant.",
    version="0.1.0",
    lifespan=lifespan,
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=[
        "http://localhost:5173",
        "http://127.0.0.1:5173",
        "http://localhost:4173",
        "http://127.0.0.1:4173",
        "http://localhost:9000",
        "http://127.0.0.1:9000",
        "http://localhost:9091",
        "http://127.0.0.1:9091",
    ],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)


@app.get("/")
def read_root() -> dict[str, str]:
    """根路径接口，用于确认后端服务已启动。"""
    return {"message": "Smart Trip Planner backend is running."}


@app.get("/health")
def health_check() -> dict[str, str | bool]:
    """健康检查接口。"""
    embedding_ready = _build_embeddings() is not None
    payload: dict[str, str | bool] = {
        "status": "ok" if embedding_ready else "degraded",
        "embedding_ready": embedding_ready,
    }
    if not embedding_ready:
        payload["embedding_error"] = get_embeddings_error() or "embedding 未就绪"
    return payload


app.include_router(trip_router)
app.include_router(export_router)
app.include_router(weather_router)
app.include_router(knowledge_router)
