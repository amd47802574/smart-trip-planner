# 阶段一：使用 Node.js 编译构建前端静态资源
FROM node:18-alpine AS build-stage
WORKDIR /app

# 复制 package.json 并安装依赖
COPY package*.json ./
RUN npm install --registry=https://registry.npmmirror.com

# 复制源码并进行打包编译
COPY . .
RUN npm run build

# 阶段二：使用 Nginx 托管编译出的静态文件
FROM nginx:stable-alpine AS production-stage

# 将前端打包后的 dist 目录复制到 Nginx 默认静态资源目录
COPY --from=build-stage /app/dist /usr/share/nginx/html

# 复制自定义 Nginx 配置，以支持 Vue Router (History 模式)
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
