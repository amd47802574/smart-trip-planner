from __future__ import annotations

import json
import logging
from typing import Any

from app.config import (
    REDIS_DEFAULT_TTL_SECONDS,
    REDIS_ENABLED,
    REDIS_KEY_PREFIX,
    REDIS_URL,
)

try:
    import redis
except ImportError:  # pragma: no cover - 依赖未安装时优雅降级
    redis = None


logger = logging.getLogger(__name__)
_redis_client: Any | None = None
_redis_unavailable_logged = False
_redis_status_logged = False


def log_cache_status() -> str:
    """输出 Redis 缓存状态，便于确认当前环境是否启用缓存。"""
    global _redis_status_logged
    if _redis_status_logged:
        return _describe_cache_status()

    _redis_status_logged = True
    status = _describe_cache_status()
    if status == "disabled":
        logger.info("[cache] Redis 未启用 (REDIS_ENABLED=false)")
    elif status == "missing_dependency":
        logger.info("[cache] Redis 已开启，但当前环境未安装 redis 依赖")
    elif status == "available":
        logger.info("[cache] Redis 可用 url=%s", REDIS_URL)
    else:
        logger.info("[cache] Redis 不可用 url=%s", REDIS_URL)
    return status


def _describe_cache_status() -> str:
    if not REDIS_ENABLED:
        return "disabled"
    if redis is None:
        return "missing_dependency"
    if _get_redis_client() is not None:
        return "available"
    return "unavailable"


def is_redis_available() -> bool:
    return _describe_cache_status() == "available"


def _build_key(key: str) -> str:
    """为缓存 key 添加统一前缀，避免不同项目之间冲突。"""
    return f"{REDIS_KEY_PREFIX}:{key}"


def _get_redis_client():
    """懒加载 Redis 客户端；不可用时返回 None。"""
    global _redis_client
    global _redis_unavailable_logged

    if not REDIS_ENABLED:
        return None
    if redis is None:
        if not _redis_unavailable_logged:
            logger.warning("Redis 已启用，但当前环境未安装 redis 依赖，缓存功能将被跳过。")
            _redis_unavailable_logged = True
        return None
    if _redis_client is not None:
        return _redis_client

    try:
        client = redis.Redis.from_url(REDIS_URL, decode_responses=True)
        client.ping()
        _redis_client = client
        return _redis_client
    except Exception as exc:  # pragma: no cover - 连接问题时优雅降级
        if not _redis_unavailable_logged:
            logger.warning("Redis 连接失败，缓存功能将被跳过：%s", exc)
            _redis_unavailable_logged = True
        return None


def get_cached_json(key: str) -> Any | None:
    """读取 JSON 缓存；命中失败或 Redis 不可用时返回 None。"""
    log_cache_status()
    client = _get_redis_client()
    if client is None:
        return None

    try:
        raw_value = client.get(_build_key(key))
        if raw_value is None:
            return None
        return json.loads(raw_value)
    except Exception as exc:  # pragma: no cover - 缓存失败不影响主流程
        logger.debug("读取 Redis 缓存失败：%s", exc)
        return None


def set_cached_json(
    key: str,
    value: Any,
    expire_seconds: int | None = None,
) -> None:
    """写入 JSON 缓存；Redis 不可用时直接跳过。"""
    client = _get_redis_client()
    if client is None:
        return

    ttl = expire_seconds or REDIS_DEFAULT_TTL_SECONDS
    try:
        client.set(_build_key(key), json.dumps(value, ensure_ascii=False), ex=ttl)
    except Exception as exc:  # pragma: no cover - 缓存失败不影响主流程
        logger.debug("写入 Redis 缓存失败：%s", exc)

