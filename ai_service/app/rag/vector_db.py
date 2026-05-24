from __future__ import annotations

import json
import re
from hashlib import md5
from pathlib import Path

from app.config import (
    BACKEND_DIR,
    CHROMA_COLLECTION_NAME,
    CHROMA_DB_DIR,
    EMBEDDING_BATCH_SIZE,
    EMBEDDING_MODEL,
    LLM_API_KEY,
    LLM_BASE_URL,
    USER_DATA_DIR,
)


DATA_DIR = BACKEND_DIR / "data"

CITY_SLUG_MAP: dict[str, str] = {
    "北京": "beijing",
    "上海": "shanghai",
    "杭州": "hangzhou",
    "南京": "nanjing",
    "重庆": "chongqing",
    "桂林": "guilin",
    "丽江": "lijiang",
    "张家界": "zhangjiajie",
    "大理": "dali",
    "厦门": "xiamen",
    "成都": "chengdu",
    "西安": "xian",
    "三亚": "sanya",
}

_GUIDE_FILENAME_SUFFIX = "_guide.md"
_SLUG_PATTERN = re.compile(r"^[a-z0-9_]+$")


def normalize_city_name(city: str) -> str:
    """去掉首尾空白及「市」后缀。"""
    trimmed = city.strip()
    if trimmed.endswith("市"):
        return trimmed[:-1]
    return trimmed


def _slug_from_filename(filename: str) -> str | None:
    """从 xxx_guide.md 文件名提取 slug。"""
    name = filename.strip()
    if name.endswith(_GUIDE_FILENAME_SUFFIX):
        slug = name[: -len(_GUIDE_FILENAME_SUFFIX)]
        return slug if slug else None
    return None


def _load_city_index() -> dict[str, str]:
    """读取 knowledge_service 维护的 city_index.json。"""
    index_path = USER_DATA_DIR / "city_index.json"
    if not index_path.exists():
        return {}
    try:
        data = json.loads(index_path.read_text(encoding="utf-8"))
    except json.JSONDecodeError:
        return {}
    if not isinstance(data, dict):
        return {}
    return {str(key): str(value) for key, value in data.items()}


def resolve_city_slug(city: str, *, require_file: bool = True) -> str:
    """根据中文城市名或 slug 解析攻略文件 slug。

    require_file=False 时用于删除向量：文件/索引可能已被 knowledge_service 先删掉，
    此时仍应能解析 slug 并清理 Chroma。
    """
    normalized = normalize_city_name(city)
    if not normalized:
        raise ValueError("城市名称不能为空。")

    slug = CITY_SLUG_MAP.get(normalized)
    if slug:
        return slug

    candidate = normalized.lower().replace(" ", "_")
    if require_file and _find_guide_file_by_slug(candidate):
        return candidate

    for key, filename in _load_city_index().items():
        if normalize_city_name(key) == normalized:
            slug = _slug_from_filename(filename)
            if not slug:
                continue
            if require_file:
                if _find_guide_file_by_slug(slug):
                    return slug
            else:
                return slug

    if not require_file:
        if candidate in CITY_SLUG_MAP.values():
            return candidate
        if _SLUG_PATTERN.match(candidate):
            return candidate

    raise ValueError(
        f"未找到城市「{normalized}」对应的攻略文件。"
        "请使用常见城市名、slug（如 beijing），或先通过知识库服务上传 xxx_guide.md 文件。"
    )


def _iter_guide_files() -> list[Path]:
    """合并内置与用户目录；同名文件优先使用 user_data。"""
    merged: dict[str, Path] = {}
    for directory in (DATA_DIR, USER_DATA_DIR):
        if not directory.exists():
            continue
        for guide_file in sorted(directory.glob("*.md*")):
            merged[guide_file.name] = guide_file
    return list(merged.values())


def _find_guide_file_by_slug(city_slug: str) -> Path | None:
    filename = f"{city_slug}_guide.md"
    user_file = USER_DATA_DIR / filename
    if user_file.exists():
        return user_file
    builtin_file = DATA_DIR / filename
    if builtin_file.exists():
        return builtin_file
    return None


def _split_markdown_into_chunks(markdown_text: str, source_name: str) -> list[dict[str, str]]:
    """按二级、三级标题切分 Markdown，返回可检索片段。"""
    chunks: list[dict[str, str]] = []
    current_title = "文档开头"
    current_lines: list[str] = []

    for line in markdown_text.splitlines():
        stripped = line.strip()
        if stripped.startswith("## ") or stripped.startswith("### "):
            if current_lines:
                chunks.append(
                    {
                        "title": current_title,
                        "text": "\n".join(current_lines).strip(),
                        "source": source_name,
                    }
                )
                current_lines = []
            current_title = stripped.lstrip("#").strip()
        elif stripped:
            current_lines.append(stripped)

    if current_lines:
        chunks.append(
            {
                "title": current_title,
                "text": "\n".join(current_lines).strip(),
                "source": source_name,
            }
        )

    return chunks


def _build_chunk_id(source: str, title: str, text: str) -> str:
    """基于 source、title 和 text 生成稳定片段 ID。"""
    digest = md5(f"{source}|{title}|{text}".encode("utf-8")).hexdigest()
    return f"{source}_{digest}"


def _build_document_text(chunk: dict[str, str]) -> str:
    """把标题和正文拼成送入向量库的文档文本。"""
    return f"{chunk['title']}\n{chunk['text']}"


def _load_chunks_from_file(guide_file: Path) -> list[dict[str, str]]:
    """读取单个攻略文件并切分为带稳定 ID 的片段。"""
    text = guide_file.read_text(encoding="utf-8")
    raw_chunks = _split_markdown_into_chunks(text, guide_file.name)
    chunks: list[dict[str, str]] = []
    for chunk in raw_chunks:
        chunks.append(
            {
                "id": _build_chunk_id(chunk["source"], chunk["title"], chunk["text"]),
                "title": chunk["title"],
                "text": chunk["text"],
                "source": chunk["source"],
            }
        )
    return chunks


def load_guide_chunks() -> list[dict[str, str]]:
    """读取 data + user_data 下的攻略文件，并切分成可检索片段。"""
    chunks: list[dict[str, str]] = []
    for guide_file in sorted(_iter_guide_files(), key=lambda item: item.name):
        chunks.extend(_load_chunks_from_file(guide_file))
    return chunks


def _extract_keywords(query: str) -> list[str]:
    """把查询语句切成简单关键词，用于回退匹配。"""
    raw_keywords = re.split(r"[\s,，。；;、]+", query)
    return [keyword.strip() for keyword in raw_keywords if keyword.strip()]


def _score_chunk(query: str, chunk_text: str) -> int:
    """按关键词出现次数给片段打分。"""
    keywords = _extract_keywords(query)
    return sum(1 for keyword in keywords if keyword in chunk_text)


def _search_guide_chunks_by_keywords(query: str, top_k: int = 3) -> list[dict[str, str]]:
    """回退方案：使用关键词匹配本地攻略片段。"""
    scored_chunks: list[tuple[int, dict[str, str]]] = []
    for chunk in load_guide_chunks():
        score = _score_chunk(query, _build_document_text(chunk))
        if score > 0:
            scored_chunks.append((score, chunk))

    scored_chunks.sort(key=lambda item: item[0], reverse=True)
    return [chunk for _, chunk in scored_chunks[:top_k]]


_EMBEDDINGS_INSTANCE = None
_EMBEDDINGS_ERROR: str | None = None


def get_embeddings_error() -> str | None:
    """返回 embedding 初始化失败原因，便于 API 返回可读错误。"""
    return _EMBEDDINGS_ERROR


def _build_embeddings():
    """创建 embedding 模型实例（进程内单例）。"""
    global _EMBEDDINGS_INSTANCE, _EMBEDDINGS_ERROR

    if _EMBEDDINGS_INSTANCE is not None:
        return _EMBEDDINGS_INSTANCE

    if not LLM_API_KEY or LLM_API_KEY.strip() in {"", "your_api_key_here"}:
        _EMBEDDINGS_ERROR = (
            "未配置有效的 LLM_API_KEY，无法生成向量。"
            "请在 ai_service/.env 中设置大模型 API Key（如 DashScope）。"
        )
        return None

    try:
        from langchain_openai import OpenAIEmbeddings
    except ImportError:
        _EMBEDDINGS_ERROR = (
            "缺少 langchain-openai 依赖，无法生成向量。"
            "请在 ai_service 目录执行 pip install -r requirements.txt 后重启服务。"
        )
        return None

    try:
        _EMBEDDINGS_INSTANCE = OpenAIEmbeddings(
            model=EMBEDDING_MODEL,
            api_key=LLM_API_KEY,
            base_url=LLM_BASE_URL or None,
            chunk_size=EMBEDDING_BATCH_SIZE,
            check_embedding_ctx_length=False,
        )
    except TypeError:
        _EMBEDDINGS_INSTANCE = OpenAIEmbeddings(
            model=EMBEDDING_MODEL,
            openai_api_key=LLM_API_KEY,
            openai_api_base=LLM_BASE_URL or None,
            chunk_size=EMBEDDING_BATCH_SIZE,
            check_embedding_ctx_length=False,
        )

    _EMBEDDINGS_ERROR = None
    return _EMBEDDINGS_INSTANCE


def _get_chroma_collection():
    """获取 Chroma collection。"""
    try:
        import chromadb
    except ImportError:
        return None

    client = chromadb.PersistentClient(path=str(CHROMA_DB_DIR))
    return client.get_or_create_collection(
        name=CHROMA_COLLECTION_NAME,
        metadata={"hnsw:space": "cosine"},
    )


def _upsert_chunks_to_chroma(chunks: list[dict[str, str]]) -> int:
    """将片段列表写入 Chroma（upsert）。"""
    if not chunks:
        return 0

    embeddings = _build_embeddings()
    collection = _get_chroma_collection()

    if embeddings is None:
        detail = get_embeddings_error() or "当前环境缺少 embedding 能力，无法写入 Chroma。"
        raise RuntimeError(detail)
    if collection is None:
        raise RuntimeError("当前环境缺少 chromadb，无法写入 Chroma。")

    documents = [_build_document_text(chunk) for chunk in chunks]
    vectors = embeddings.embed_documents(documents)
    ids = [chunk["id"] for chunk in chunks]
    metadatas = [
        {
            "title": chunk["title"],
            "source": chunk["source"],
        }
        for chunk in chunks
    ]

    collection.upsert(
        ids=ids,
        documents=documents,
        metadatas=metadatas,
        embeddings=vectors,
    )
    return len(chunks)


def delete_city_from_chroma(city_slug: str) -> int:
    """按 source 文件名删除指定城市的向量片段。"""
    collection = _get_chroma_collection()
    if collection is None:
        return 0

    source_name = f"{city_slug}_guide.md"
    existing = collection.get(where={"source": source_name}, include=[])
    ids = existing.get("ids", []) if existing else []
    if ids:
        collection.delete(ids=ids)
    return len(ids)


def ingest_city_to_chroma(city_slug: str) -> int:
    """
    增量更新指定城市攻略：先删旧向量，再写入新片段。

    优先读取 user_data，其次读取内置 data。
    """
    guide_file = _find_guide_file_by_slug(city_slug)
    if guide_file is None:
        raise RuntimeError(f"未找到城市 slug={city_slug} 对应的攻略文件。")

    source_name = guide_file.name
    delete_city_from_chroma(city_slug)
    chunks = _load_chunks_from_file(guide_file)
    return _upsert_chunks_to_chroma(chunks)


def ingest_guide_chunks_to_chroma() -> int:
    """
    把本地攻略片段写入 Chroma。

    流程是：
    1. 创建 embedding 模型
    2. 获取 Chroma collection
    3. 读取并切分本地攻略
    4. 生成向量
    5. 把向量、文本和 metadata 一起写入 Chroma
    """
    chunks = load_guide_chunks()
    return _upsert_chunks_to_chroma(chunks)


def _search_guide_chunks_by_chroma(query: str, top_k: int = 3) -> list[dict[str, str]]:
    """优先使用 Chroma 做向量检索。"""
    embeddings = _build_embeddings()
    collection = _get_chroma_collection()

    if embeddings is None or collection is None:
        return []
    if collection.count() == 0:
        return []

    query_embedding = embeddings.embed_query(query)
    result = collection.query(
        query_embeddings=[query_embedding],
        n_results=top_k,
        include=["documents", "metadatas"],
    )

    documents = result.get("documents", [[]])[0]
    metadatas = result.get("metadatas", [[]])[0]

    matched_chunks: list[dict[str, str]] = []
    for document, metadata in zip(documents, metadatas):
        title = metadata.get("title", "未命名片段") if metadata else "未命名片段"
        source = metadata.get("source", "未知来源") if metadata else "未知来源"
        text = document.split("\n", 1)[1] if "\n" in document else document
        matched_chunks.append(
            {
                "title": title,
                "text": text,
                "source": source,
            }
        )

    return matched_chunks


def search_guide_chunks(query: str, top_k: int = 3) -> list[dict[str, str]]:
    """
    从本地攻略片段里找最相关的 top_k 条结果。

    优先走 Chroma 向量检索；如果当前环境还没准备好，再回退到关键词检索。
    """
    chroma_results = _search_guide_chunks_by_chroma(query=query, top_k=top_k)
    if chroma_results:
        return chroma_results
    return _search_guide_chunks_by_keywords(query=query, top_k=top_k)
