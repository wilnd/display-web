# 网址整合墙

一个双端口的网址整合墙应用，包含面向访问者的 Portal 端和面向管理员的 Admin 端。

## 技术栈

- 后端：Java 17 + Spring Boot 3
- 前端：React + Vite + TypeScript + Tailwind + shadcn/ui
- 数据库：MySQL 8
- 部署：Docker + docker-compose

## 项目结构

```
repo/
  apps/
    server-java/        # Spring Boot 后端
      src/main/java/... 
      src/main/resources/
        static/portal/  # Portal 前端静态文件
        static/admin/   # Admin 前端静态文件
      Dockerfile
    portal-ui/          # Portal 前端源码
    admin-ui/           # Admin 前端源码
  docker-compose.yml
  .env.example
  README.md
```

## 功能特性

### Portal 端 (端口 8084)
- 展示网址卡片列表
- 支持搜索和无限滚动
- 站点预览（iframe 或图片）
- 访问统计显示
- 响应式设计

### Admin 端 (端口 8085)
- 管理员登录认证
- 站点管理（增删改查）
- 拖拽排序
- OG 元数据自动获取
- 访问统计查看

## 开发环境搭建

### 方法一：使用启动脚本（推荐）

```bash
# 给脚本添加执行权限
chmod +x start-dev.sh

# 运行启动脚本
./start-dev.sh
```

### 方法二：手动启动

1. 安装依赖：
   ```bash
   # 前端依赖
   cd apps/portal-ui && pnpm install && cd ../..
   cd apps/admin-ui && pnpm install && cd ../..
   
   # 启动 MySQL
   docker compose up -d mysql
   ```

2. 构建前端：
   ```bash
   cd apps/portal-ui && pnpm build && cd ../..
   cd apps/admin-ui && pnpm build && cd ../..
   ```

3. 启动后端：
   ```bash
   # 构建后端
   cd apps/server-java && ./mvnw clean package -DskipTests && cd ../..
   
   # 启动应用
   cd apps/server-java && java -jar target/server-java.jar --server.port=8084 --app.admin-port=8085
   ```

## 环境变量

复制 `.env.example` 到 `.env` 并根据需要修改配置。

## Docker 部署

```bash
docker-compose up -d
```

Portal 端口：8084
Admin 端口：8085

## API 接口

### 健康检查
- `GET /api/health` - 健康检查

### 认证接口 (仅 Admin 端口)
- `POST /api/auth/login` - 登录
- `POST /api/auth/logout` - 登出
- `GET /api/auth/me` - 获取当前用户信息

### 站点接口
- `GET /api/sites` - 获取站点列表
- `POST /api/sites/{id}/visit` - 记录站点访问
- `POST /api/portal/visit` - 记录 Portal 访问

### 管理接口 (仅 Admin 端口)
- `POST /api/admin/sites` - 创建站点
- `PUT /api/admin/sites/{id}` - 更新站点
- `DELETE /api/admin/sites/{id}` - 删除站点
- `PATCH /api/admin/sites/reorder` - 批量更新站点排序

### 统计接口
- `GET /api/stats` - 获取访问统计

### OG 元数据接口
- `GET /api/og?url={url}` - 获取网站 OG 元数据

## 数据库设计

### site 表
```sql
CREATE TABLE site (
  id            VARCHAR(36) PRIMARY KEY,
  title         VARCHAR(255) NOT NULL,
  url           VARCHAR(512) NOT NULL UNIQUE,
  description   TEXT NULL,
  image_url     VARCHAR(512) NULL,
  order_index   INT NOT NULL DEFAULT 0,
  total_visits  BIGINT NOT NULL DEFAULT 0,
  created_at    DATETIME NOT NULL,
  updated_at    DATETIME NOT NULL
);
```

### global_stat 表
```sql
CREATE TABLE global_stat (
  id           INT PRIMARY KEY,
  portal_views BIGINT NOT NULL DEFAULT 0
);
```

### admin_user 表
```sql
CREATE TABLE admin_user (
  id            BIGINT PRIMARY KEY AUTO_INCREMENT,
  username      VARCHAR(64) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  enabled       TINYINT(1) NOT NULL DEFAULT 1,
  created_at    DATETIME NOT NULL,
  updated_at    DATETIME NOT NULL
);
```