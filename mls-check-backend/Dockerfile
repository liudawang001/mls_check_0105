# ============================================
# 设计部工作量考核系统 - 后端 Dockerfile
# 基于 OpenJDK 8
# ============================================

FROM openjdk:8-jdk-alpine

LABEL maintainer="MLS Check System"
LABEL description="设计部工作量考核系统 - 后端服务"

# 设置工作目录
WORKDIR /app

# 创建图片存储目录
RUN mkdir -p /app/uploads

# 设置时区为上海
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 复制 jar 包
COPY target/mls-check-backend-1.0.0.jar app.jar

# 暴露端口
EXPOSE 8082

# 设置 JVM 参数
ENV JAVA_OPTS="-Xms256m -Xmx512m"

# 启动命令
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar -Dspring.profiles.active=prod app.jar"]

