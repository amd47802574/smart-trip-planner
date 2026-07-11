#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$ROOT_DIR"

echo "==> 智能旅行助手 CentOS / Linux 一键部署"

if ! command -v docker >/dev/null 2>&1; then
  echo "错误: 未检测到 Docker，请先安装 Docker Engine。"
  exit 1
fi

if ! docker compose version >/dev/null 2>&1; then
  echo "错误: 未检测到 Docker Compose 插件，请先安装 docker-compose-plugin。"
  exit 1
fi

if [ ! -f .env ]; then
  if [ -f .env.example ]; then
    cp .env.example .env
    echo "已从 .env.example 创建 .env，请按需修改 DOCKER_REGISTRY_MIRROR 等配置。"
  fi
fi

if [ -f .env ]; then
  set -a
  # shellcheck disable=SC1091
  source .env
  set +a
fi

export DOCKER_REGISTRY_MIRROR="${DOCKER_REGISTRY_MIRROR:-docker.m.daocloud.io}"

if [ ! -f ai_service/.env ]; then
  cp ai_service/.env.example ai_service/.env
  echo "已从 ai_service/.env.example 创建 ai_service/.env，请先编辑 ai_service/.env 填写密钥后重新执行: bash deploy.sh"
  exit 1
fi

if grep -Eq 'your_api_key_here|your_llm_model_here|your_amap_api_key' ai_service/.env; then
  echo "错误: ai_service/.env 中仍有占位符，请填写 LLM_API_KEY、LLM_MODEL、AMAP_API_KEY 等真实配置。"
  exit 1
fi

mkdir -p ai_service/db ai_service/user_data

BASE_IMAGES=(
  redis:7-alpine
  mysql:8.0
  python:3.10-slim
  maven:3.9-eclipse-temurin-17
  eclipse-temurin:17-jre
  node:18-alpine
  nginx:stable-alpine
)

MIRROR_CANDIDATES=(
  "$DOCKER_REGISTRY_MIRROR"
  docker.m.daocloud.io
  docker.1ms.run
  docker.1panel.live
)

pull_image_with_mirror() {
  local image=$1
  local mirror seen=()

  for mirror in "${MIRROR_CANDIDATES[@]}"; do
    [ -z "$mirror" ] && continue
    local duplicate=false
    for s in "${seen[@]}"; do
      if [ "$s" = "$mirror" ]; then
        duplicate=true
        break
      fi
    done
    $duplicate && continue
    seen+=("$mirror")

    echo "==> 尝试拉取 ${mirror}/${image}"
    if docker pull "${mirror}/${image}"; then
      export DOCKER_REGISTRY_MIRROR="$mirror"
      return 0
    fi
    echo "    失败，尝试下一个镜像源..."
  done

  echo "错误: 无法拉取镜像 ${image}。"
  echo "请检查网络，或在 .env 中设置可用的 DOCKER_REGISTRY_MIRROR。"
  return 1
}

echo "==> 预拉取基础镜像（使用国内镜像代理，避免直连 docker.io 超时）"
for image in "${BASE_IMAGES[@]}"; do
  pull_image_with_mirror "$image"
done
echo "==> 使用镜像代理: ${DOCKER_REGISTRY_MIRROR}"

echo "==> 构建并启动所有服务（首次构建可能需 10~30 分钟）"
docker compose up -d --build

echo "==> 等待 ai-service 就绪"
for _ in $(seq 1 60); do
  if curl -sf http://127.0.0.1:9000/health >/dev/null 2>&1; then
    break
  fi
  sleep 5
done

if ! curl -sf http://127.0.0.1:9000/health >/dev/null 2>&1; then
  echo "警告: ai-service 健康检查超时，请执行 docker compose logs ai-service 排查。"
else
  echo "==> 初始化 RAG 向量库（首次部署必须执行）"
  docker compose exec -T ai-service python scripts/ingest_data.py || {
    echo "警告: 向量库初始化失败，请稍后手动执行:"
    echo "  docker compose exec ai-service python scripts/ingest_data.py"
  }
fi

echo
echo "部署完成。"
echo "  前端页面: http://<服务器IP>:8081"
echo "  Java API: http://<服务器IP>:9090"
echo "  知识库服务: http://<服务器IP>:9091"
echo "  AI 服务:  http://<服务器IP>:9000"
echo
echo "常用命令:"
echo "  docker compose ps"
echo "  docker compose logs -f"
echo "  docker compose down"
