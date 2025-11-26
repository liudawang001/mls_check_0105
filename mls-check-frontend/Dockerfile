# ============================================
# 设计部工作量考核系统 - 前端 Dockerfile
# 多阶段构建
# ============================================

# 阶段一：构建
FROM node:18-alpine as builder

WORKDIR /app

# 复制 package.json 和 lock 文件
COPY package*.json ./

# 安装依赖
RUN npm install

# 复制源代码
COPY . .

# 构建生产版本
RUN npm run build

# ============================================
# 阶段二：运行
# ============================================
FROM nginx:alpine

LABEL maintainer="MLS Check System"
LABEL description="设计部工作量考核系统 - 前端服务"

# 复制构建产物
COPY --from=builder /app/dist /usr/share/nginx/html

# 复制 Nginx 配置
COPY nginx.conf /etc/nginx/conf.d/default.conf

# 暴露端口
EXPOSE 80

# 启动 Nginx
CMD ["nginx", "-g", "daemon off;"]

