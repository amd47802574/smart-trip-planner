# 阶段一：使用 Node.js 编译构建前端静态资源
ARG REGISTRY_MIRROR=docker.m.daocloud.io
FROM ${REGISTRY_MIRROR}/node:18-alpine AS build-stage
WORKDIR /app

ARG VITE_API_BASE_URL=
ARG VITE_API_PREFIX=/api
ARG VITE_AMAP_JS_KEY=
ENV VITE_API_BASE_URL=$VITE_API_BASE_URL
ENV VITE_API_PREFIX=$VITE_API_PREFIX
ENV VITE_AMAP_JS_KEY=$VITE_AMAP_JS_KEY

# 复制依赖清单并安装 Vue 及相关前端包（vue、vite、ant-design-vue 等）
COPY package*.json ./
RUN npm install --registry=https://registry.npmmirror.com

# 复制源码并进行打包编译
COPY . .
RUN npm run build

# 阶段二：使用 Nginx 托管编译出的静态文件
ARG REGISTRY_MIRROR=docker.m.daocloud.io
FROM ${REGISTRY_MIRROR}/nginx:stable-alpine AS production-stage

# 复制自定义 Nginx 配置
COPY nginx.conf /etc/nginx/conf.d/default.conf

# 将前端打包后的 dist 目录复制到 Nginx 默认静态资源目录
COPY --from=build-stage /app/dist /usr/share/nginx/html
EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
