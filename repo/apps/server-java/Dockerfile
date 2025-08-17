# 多阶段构建 - Node 阶段
FROM node:18-alpine AS node-builder

WORKDIR /app

# 复制前端代码
COPY apps/portal-ui/package.json ./apps/portal-ui/
COPY apps/admin-ui/package.json ./apps/admin-ui/

# 安装 pnpm
RUN npm install -g pnpm

# 安装前端依赖
RUN cd apps/portal-ui && pnpm install
RUN cd apps/admin-ui && pnpm install

# 复制前端源码
COPY apps/portal-ui ./apps/portal-ui
COPY apps/admin-ui ./apps/admin-ui

# 构建前端
RUN cd apps/portal-ui && pnpm build
RUN cd apps/admin-ui && pnpm build

# 多阶段构建 - Java 阶段
FROM eclipse-temurin:17-jre-alpine AS java-builder

WORKDIR /app

# 安装 Maven
RUN apk add --no-cache maven

# 复制后端代码
COPY apps/server-java/pom.xml ./apps/server-java/
COPY apps/server-java/src ./apps/server-java/src

# 构建后端
RUN cd apps/server-java && mvn package -DskipTests

# 最终阶段
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# 从 Node 阶段复制构建好的前端静态资源
COPY --from=node-builder /app/apps/server-java/src/main/resources/static ./apps/server-java/src/main/resources/static

# 从 Java 阶段复制构建好的 JAR 文件
COPY --from=java-builder /app/apps/server-java/target/server-java.jar ./server-java.jar

# 暴露端口
EXPOSE 8084 8085

# 启动应用
ENTRYPOINT ["java", "-jar", "server-java.jar"]