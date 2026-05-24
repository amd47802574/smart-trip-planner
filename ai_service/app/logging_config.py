from __future__ import annotations

import logging
import sys


def configure_logging(level: int = logging.INFO) -> None:
    """初始化应用日志格式，便于在控制台观察处理流程。"""
    root = logging.getLogger()
    if root.handlers:
        root.setLevel(level)
        return

    logging.basicConfig(
        level=level,
        format="%(asctime)s | %(message)s",
        datefmt="%Y-%m-%d %H:%M:%S",
        stream=sys.stdout,
    )

    # 降低第三方库噪音，保留本项目的 INFO 流程日志
    for noisy_logger in ("httpx", "httpcore", "urllib3", "chromadb", "openai"):
        logging.getLogger(noisy_logger).setLevel(logging.WARNING)
