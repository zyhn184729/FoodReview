# 矿大外卖你知我知（CommentTogether）

一个面向校园场景的外卖点评社区：用户可以浏览商家、发布带评分和图片的食评、评论互动；管理员可以在后台管理用户、商家、帖子与评论，查看数据看板并导出 Excel。

项目采用前后端分离开发、后端一体化交付：前端构建产物已放入后端 `static` 目录，打包后单个 JAR 即可同时提供页面和 API。

## 功能特性

**用户端**

- 注册 / 登录 / 退出，JWT 鉴权（默认 7 天有效）
- 密保问题找回密码（学号密保或自定义密保码）
- 商家列表、分类筛选、商家详情与商家食评
- 食评发布、编辑、删除（1–5 星评分、多图上传、关联商家）
- 推荐流 / 最新流 / 站长精选、帖子详情、评论与删除自己的评论
- 个人中心：资料修改、密码修改、我的帖子、我的评论
- WebSocket 实时在线人数与动态推送

**管理端**

- 独立的管理端登录入口（`#/admin/login`），用户端与管理端 Token 分离
- 数据看板：用户/商家/帖子/评论统计、评分分布、每日新增趋势、热门商家（ECharts）
- 用户管理：搜索分页、用户详情、级联删除或匿名化处理
- 商家管理：新增、编辑、查看关联帖子
- 帖子管理：分页查询、删除、关联/取消关联商家、设置站长精选
- 评论管理：分页查询、删除
- Excel 导出：用户、帖子、评论数据（Apache POI）
- 远程图片导入：按 URL 抓取图片到本地存储或 OSS

**工程能力**

- Caffeine 本地缓存（可切换 Redis），Spring Task 每 10 分钟刷新聚合缓存
- 本地磁盘或阿里云 OSS 两种图片存储方式
- 统一响应体、全局异常处理、参数校验、PageHelper 分页
- springdoc-openapi 自动生成接口文档，Actuator 健康检查

## 技术栈

| 层次 | 技术 |
| --- | --- |
| 后端 | Java 21、Spring Boot 3.3.5、MyBatis、MySQL 8、PageHelper、JWT（jjwt 0.12.6）、Spring Cache + Caffeine / Redis、Spring WebSocket、Springdoc OpenAPI、Apache POI、阿里云 OSS SDK、Lombok |
| 前端 | Vue 3.5、Vite 5、Element Plus、Vue Router（hash 模式）、Pinia、Axios、ECharts、Day.js |
| 部署 | Spring Boot 内嵌 Tomcat；可选 Nginx 反向代理 |

## 目录结构

```text
FoodReview/
├── backend/                  # Spring Boot 后端
│   ├── src/main/java/com/cumt/foodreview/
│   │   ├── common/           # 统一响应、异常、分页、用户上下文
│   │   ├── config/           # JWT、鉴权拦截器、Web、WebSocket、存储等配置
│   │   ├── controller/       # 用户端与管理端 REST 接口
│   │   ├── dto/ entity/ mapper/
│   │   ├── service/          # 业务服务（缓存、统计、导出、上传等）
│   │   └── websocket/        # 实时消息处理
│   ├── src/main/resources/
│   │   ├── application.yml   # 主配置（支持环境变量覆盖）
│   │   ├── application-redis.yml
│   │   ├── mapper/           # MyBatis XML
│   │   └── static/           # 前端构建产物，后端直接托管
│   └── uploads/              # 本地图片存储目录（运行时生成）
├── frontend/                 # Vue 3 前端
│   ├── src/api/              # Axios 封装与接口定义
│   ├── src/router/           # 路由与登录守卫
│   ├── src/stores/           # Pinia 用户/管理员状态
│   ├── src/layouts/          # 用户端、管理端布局
│   ├── src/views/            # 页面（含 admin/ 子目录）
│   └── vite.config.js        # 开发代理 /api、/uploads、/ws → 8080
├── sql/                      # 建表、种子数据、增量迁移脚本
├── deploy/nginx.conf         # 可选 Nginx 生产配置
└── docs/                     # Postman 接口集合与页面截图
```

## 环境要求

- JDK 21+
- Maven 3.9+
- MySQL 8.0+
- Node.js 18+（仅前端开发/重新构建时需要）
- Redis（可选，用于多实例共享缓存）

## 快速开始

### 1. 初始化数据库

```bash
mysql -uroot -p < sql/01_schema.sql
mysql -uroot -p < sql/02_seed.sql
```

`02_seed.sql` 可选，用于填充演示商家、食评和用户。已有旧库时再按需执行增量迁移脚本 `03_security_question.sql`、`04_post_featured.sql`（均可重复执行）。

### 2. 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端默认运行在 `http://localhost:8080`，并直接托管已构建的前端页面。数据库默认连接本机 `comment_together` 库，可用环境变量覆盖（见下节）。

打包运行：

```bash
mvn package -DskipTests
java -jar target/comment-together.jar
```

### 3. 前端开发（可选）

```bash
cd frontend
npm install
npm run dev        # http://localhost:5173，自动代理到后端 8080
npm run build      # 生成 dist/
```

开发模式下 Vite 会代理 `/api`、`/uploads` 和 `/ws`。若修改了前端并希望由后端单 JAR 提供新页面，将 `frontend/dist/` 中的内容复制到 `backend/src/main/resources/static/`，再重新构建后端。

### 4. 访问

| 入口 | 地址 |
| --- | --- |
| 用户端首页 | <http://localhost:8080/> |
| 管理端登录 | <http://localhost:8080/#/admin/login> |
| 接口文档（Swagger UI） | <http://localhost:8080/swagger-ui.html> |
| OpenAPI JSON | <http://localhost:8080/v3/api-docs> |
| 健康检查 | <http://localhost:8080/api/health> |

演示账号（来自 `sql/02_seed.sql`，**生产环境务必修改**）：

| 角色 | 用户名 | 密码 |
| --- | --- | --- |
| 管理员 | `admin` | `admin123` |
| 普通用户 | `xiaoyu` | `123456` |

示例用户的自定义密保码为 `cumt2026`，其余示例用户密码同为 `123456`。

## 配置说明

配置集中在 `backend/src/main/resources/application.yml`，所有关键项均支持环境变量覆盖：

| 环境变量 | 说明 | 默认值 |
| --- | --- | --- |
| `SERVER_PORT` | 后端端口 | `8080` |
| `DB_HOST` / `DB_PORT` / `DB_NAME` | MySQL 地址、端口、库名 | `localhost` / `3306` / `comment_together` |
| `DB_USER` / `DB_PASSWORD` | 数据库账号密码 | `root` / 本地开发默认值 |
| `CACHE_TYPE` | 缓存类型（`caffeine` 或 `redis`） | `caffeine` |
| `REDIS_HOST` / `REDIS_PORT` / `REDIS_PASSWORD` | Redis 连接信息 | `localhost` / `6379` / 空 |
| `JWT_SECRET` / `JWT_EXPIRE_HOURS` | 签名密钥与有效期（小时） | 开发默认值 / `168` |
| `APP_UPLOAD_DIR` / `APP_PUBLIC_BASE_URL` | 本地上传目录与外链前缀 | `./uploads` / 空 |
| `OSS_ENABLED` | 是否启用阿里云 OSS | `false` |
| `OSS_ENDPOINT` / `OSS_ACCESS_KEY_ID` / `OSS_ACCESS_KEY_SECRET` / `OSS_BUCKET` / `OSS_PUBLIC_BASE_URL` | OSS 连接与访问配置 | 空 |

启用 Redis 共享缓存：

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=redis
```

生产环境请至少修改数据库密码、JWT 密钥和管理员密码，并按需设置 `APP_PUBLIC_BASE_URL` 或 OSS 配置，否则上传的图片链接可能无法访问。

## 主要接口

所有接口以 `/api` 为前缀，统一返回 `{ code, message, data }`；需要登录的接口在请求头携带 `Authorization: Bearer <token>`。

| 分组 | 路径 | 说明 |
| --- | --- | --- |
| 认证 | `/api/auth/register`、`/login`、`/logout`、`/me` | 用户注册登录 |
| 找回密码 | `/api/auth/forgot/verify`、`/forgot/reset` | 密保验证与重置 |
| 个人中心 | `/api/me`、`/me/posts`、`/me/comments`、`/me/profile`、`/me/password` | 资料与密码管理 |
| 商家 | `/api/merchants`、`/{sid}`、`/{sid}/posts`、`/options` | 商家查询 |
| 帖子 | `/api/posts`、`/{pid}`、`/{pid}/comments` | 食评列表、详情、评论 |
| 帖子（需登录） | `POST /api/posts`、`PUT/DELETE /api/posts/{pid}`、`POST /api/posts/{pid}/comments` | 发布与互动 |
| 评论（需登录） | `DELETE /api/comments/{cid}` | 删除评论 |
| 上传 | `POST /api/upload` | 图片上传 |
| 管理端认证 | `POST /api/admin/auth/login` | 管理员登录 |
| 管理端 | `/api/admin/users`、`/merchants`、`/posts`、`/comments`、`/stats`、`/export/*`、`/media/import` | 后台管理、统计、导出 |

完整请求示例见 `docs/CommentTogether.postman_collection.json`（可直接导入 Postman），在线调试见 Swagger UI。

## 数据库设计

| 表 | 说明 |
| --- | --- |
| `app_user` | 用户与管理员，BCrypt 密码、角色（USER/ADMIN）、状态、密保信息 |
| `merchant` | 商家信息：名称、图片、简介、分类 |
| `post` | 食评帖子：作者、商家、标题、正文、1–5 星评分、图片 JSON、精选标记、软删除 |
| `comment` | 评论：帖子、作者、内容、软删除 |

## 部署

单 JAR 部署时只需 JDK 与 MySQL：

```bash
mvn -f backend/pom.xml package -DskipTests
java -jar backend/target/comment-together.jar
```

如需 Nginx 托管静态资源并反向代理 API/图片/WebSocket，可参考 `deploy/nginx.conf`，部署前请将其中 `root` 改为实际的 `frontend/dist` 绝对路径，并按需调整 `server_name` 与 HTTPS 配置。

## 测试与截图

```bash
cd backend && mvn test
```

页面截图位于 `docs/screenshots/`，包含首页、登录、商家、食评详情、个人中心、写评价以及各管理端页面和移动端视图。
