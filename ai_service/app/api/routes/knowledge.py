from __future__ import annotations

from fastapi import APIRouter, HTTPException
from pydantic import BaseModel, Field

from app.rag.vector_db import (
    CITY_SLUG_MAP,
    delete_city_from_chroma,
    ingest_city_to_chroma,
    ingest_guide_chunks_to_chroma,
    normalize_city_name,
    resolve_city_slug,
)

router = APIRouter(prefix="/api/knowledge", tags=["knowledge"])


class IngestRequest(BaseModel):
    city: str = Field(..., description="城市中文名，如：北京")


@router.post("/ingest")
def ingest_city(request: IngestRequest) -> dict:
    """按城市增量更新向量库（先删该城市旧向量，再插入新片段）。"""
    city = normalize_city_name(request.city)
    try:
        slug = resolve_city_slug(city)
    except ValueError as exc:
        raise HTTPException(status_code=400, detail=str(exc)) from exc

    try:
        written_count = ingest_city_to_chroma(city_slug=slug)
    except RuntimeError as exc:
        raise HTTPException(status_code=500, detail=str(exc)) from exc

    filename = f"{slug}_guide.md"
    return {
        "success": True,
        "city": city,
        "source": filename,
        "written_count": written_count,
    }


@router.post("/rebuild")
def rebuild_all() -> dict:
    """全量重建向量库（读取 data + user_data 下全部攻略）。"""
    try:
        written_count = ingest_guide_chunks_to_chroma()
    except RuntimeError as exc:
        raise HTTPException(status_code=500, detail=str(exc)) from exc

    return {
        "success": True,
        "written_count": written_count,
        "message": "全量向量重建完成",
    }


@router.delete("/{city}")
def delete_city_vectors(city: str) -> dict:
    """删除指定城市在 Chroma 中的向量片段。"""
    normalized = normalize_city_name(city)
    try:
        slug = resolve_city_slug(normalized, require_file=False)
    except ValueError as exc:
        raise HTTPException(status_code=404, detail=str(exc)) from exc

    deleted_count = delete_city_from_chroma(slug)
    return {
        "success": True,
        "city": normalized,
        "source": f"{slug}_guide.md",
        "deleted_count": deleted_count,
    }


@router.get("/cities")
def list_supported_cities() -> dict:
    """返回内置城市 slug 映射，便于上传端校验。"""
    return {"cities": CITY_SLUG_MAP}
