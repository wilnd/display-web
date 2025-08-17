#!/bin/bash

# 启动开发环境的脚本

echo "正在启动网址整合墙开发环境..."

# 启动 MySQL 数据库
echo "正在启动 MySQL 数据库..."
docker compose up -d mysql

# 等待数据库启动
echo "等待数据库启动..."
sleep 10

# 安装前端依赖
echo "正在安装前端依赖..."
cd /Users/chenhao/code/personal/display-web/repo/apps/portal-ui && pnpm install
cd /Users/chenhao/code/personal/display-web/repo/apps/admin-ui && pnpm install

# 构建前端
echo "正在构建前端..."
cd /Users/chenhao/code/personal/display-web/repo/apps/portal-ui && pnpm build
cd /Users/chenhao/code/personal/display-web/repo/apps/admin-ui && pnpm build

# 构建后端
echo "正在构建后端..."
cd /Users/chenhao/code/personal/display-web/repo/apps/server-java && ./mvnw clean package -DskipTests

# 启动应用
echo "正在启动应用..."
cd /Users/chenhao/code/personal/display-web/repo/apps/server-java && java -jar target/server-java.jar --server.port=8084 --app.admin-port=8085