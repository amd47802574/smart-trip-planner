FROM python:3.10-slim

WORKDIR /app

# 安装 C++ 编译环境以及 SQLite3 的依赖
RUN apt-get update && apt-get install -y --no-install-recommends \
    build-essential \
    python3-dev \
    sqlite3 \
    && rm -rf /var/lib/apt/lists/*

# 复制依赖文件并安装 Python 包
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt -i https://mirrors.aliyun.com/pypi/simple/

# 安装 pysqlite3-binary 以兼容 ChromaDB 要求的 sqlite3>=3.35.0
RUN pip install --no-cache-dir pysqlite3-binary -i https://mirrors.aliyun.com/pypi/simple/

# 复制项目代码
COPY . .

# 创建持久化数据库存储目录
RUN mkdir -p db

# 暴露 FastAPI 运行端口
EXPOSE 9000

# 启动服务
CMD ["uvicorn", "app.api.main:app", "--host", "0.0.0.0", "--port", "9000"]
