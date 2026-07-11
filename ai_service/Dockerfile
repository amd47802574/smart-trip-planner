ARG REGISTRY_MIRROR=docker.m.daocloud.io
FROM ${REGISTRY_MIRROR}/python:3.10-slim

# 替换 Debian 国内清华源（兼容 debian.sources 与旧版 sources.list）
RUN if [ -f /etc/apt/sources.list.d/debian.sources ]; then \
      sed -i 's/deb.debian.org/mirrors.tuna.tsinghua.edu.cn/g' /etc/apt/sources.list.d/debian.sources; \
      sed -i 's/security.debian.org/mirrors.tuna.tsinghua.edu.cn/g' /etc/apt/sources.list.d/debian.sources; \
    fi \
    && if [ -f /etc/apt/sources.list ]; then \
      sed -i 's/deb.debian.org/mirrors.tuna.tsinghua.edu.cn/g' /etc/apt/sources.list; \
      sed -i 's/security.debian.org/mirrors.tuna.tsinghua.edu.cn/g' /etc/apt/sources.list; \
    fi

WORKDIR /app

# ========= 核心修改：从源码编译 SQLite =========
RUN apt-get update && apt-get install -y --no-install-recommends \
    wget \
    ca-certificates \
    build-essential \
    python3-dev \
    && rm -rf /var/lib/apt/lists/* \
    && \
    # 下载 SQLite 源码包（版本 3.45.0，2024年发布）
    wget https://www.sqlite.org/2024/sqlite-autoconf-3450000.tar.gz \
    && tar xzf sqlite-autoconf-3450000.tar.gz \
    && cd sqlite-autoconf-3450000 \
    && ./configure --prefix=/usr/local \
    && make \
    && make install \
    && cd .. \
    && \
    # 更新动态链接库缓存
    ldconfig \
    && \
    # 清理源码文件
    rm -rf sqlite-autoconf-3450000*
# ========= 修改结束 =========

# 复制依赖文件并安装 Python 包
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt -i https://pypi.tuna.tsinghua.edu.cn/simple

# 复制项目代码
COPY . .

# 创建持久化数据库存储目录
RUN mkdir -p db

EXPOSE 9000

CMD ["uvicorn", "app.api.main:app", "--host", "0.0.0.0", "--port", "9000"]
