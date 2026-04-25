# 职途罗盘 Job Compass

<p align="center">
  <strong>就业市场洞察与简历优化系统</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-blue" alt="Java 17" />
  <img src="https://img.shields.io/badge/Spring_Boot-3.3.5-green" alt="Spring Boot 3.3.5" />
  <img src="https://img.shields.io/badge/Vue-3.5-brightgreen" alt="Vue 3" />
  <img src="https://img.shields.io/badge/MySQL-8.0-orange" alt="MySQL 8.0" />
  <img src="https://img.shields.io/badge/Redis-5.0+-red" alt="Redis" />
  <img src="https://img.shields.io/badge/License-MIT-yellow" alt="MIT License" />
</p>

---

## 项目简介

职途罗盘是一个面向求职者的全栈 Web 应用，提供**市场洞察分析**、**AI 简历诊断**和**岗位匹配推荐**三大核心能力。系统通过可视化图表展示就业市场趋势，利用 AI 网关（远程大模型 + 本地规则引擎双模式）对简历与目标岗位进行多维度匹配分析，生成结构化诊断报告与 7 天行动计划，帮助求职者精准定位技能缺口、高效提升竞争力。

## 核心特性

- **市场洞察看板**：技能热度排行、薪资分布图、岗位趋势曲线，支持多维度筛选联动
- **AI 简历诊断**：JD 解析 → 岗位画像提取 → 简历匹配评分 → 缺口分析 → 证据链映射 → 7 天行动计划，全流程异步任务驱动
- **AI 网关双模式**：远程 GLM-4-Flash 大模型 + 本地规则引擎降级，mock 模式零配置即可运行
- **合规三模展示**：演示模式 / 摘要模式 / 完整模式，生产环境默认摘要展示，保护用户隐私
- **岗位收藏管理**：一键收藏 / 取消，收藏列表支持分页浏览与快速跳转
- **安全与限流**：JWT 认证 + Token 黑名单、接口速率限制、请求 ID 链路追踪
- **180 天自动清理**：简历原文定时清理，合规数据保留策略

## 技术栈

### 后端

| 技术 | 版本 | 说明 |
|---|---|---|
| Java | 17 | 运行环境 |
| Spring Boot | 3.3.5 | 基础框架 |
| Spring Security | 6.x | 认证与鉴权 |
| MyBatis-Plus | 3.5.8 | ORM 框架 |
| MySQL | 8.0+ | 关系型数据库 |
| Redis | 5.0+ | 缓存 / Token 黑名单 |
| JJWT | 0.12.6 | JWT 令牌 |
| Knife4j | 4.5.0 | API 文档（OpenAPI 3） |
| Apache POI | 5.2.5 | Excel 导出 |
| OkHttp | 4.x | AI 网关 HTTP 客户端 |

### 前端

| 技术 | 版本 | 说明 |
|---|---|---|
| Vue | 3.5.x | UI 框架（Composition API） |
| Vite | 5.4.x | 构建工具 |
| Element Plus | 2.9.x | UI 组件库 |
| ECharts | 5.5.x | 数据可视化 |
| Pinia | 2.2.x | 状态管理 |
| Vue Router | 4.5.x | 路由 |
| Axios | 1.7.x | HTTP 客户端 |

## 项目结构

```
job-compass/
├── backend/                    # 后端 Spring Boot 项目
│   ├── pom.xml                 # Maven 依赖配置
│   ├── .env.example            # 环境变量模板
│   ├── README.md               # 后端说明
│   └── src/main/
│       ├── java/com/vibecoding/jobcompass/
│       │   ├── JobCompassApplication.java       # 启动类
│       │   ├── common/                          # 公共模块
│       │   │   ├── api/                         # 统一响应结构
│       │   │   ├── exception/                   # 异常体系（业务/AI/限流）
│       │   │   ├── paging/                      # 分页工具
│       │   │   ├── security/                    # Security 工具类
│       │   │   └── web/                         # 限流拦截器 / 请求 ID
│       │   ├── config/                          # 框架配置
│       │   │   ├── SecurityConfig.java          # Spring Security 配置
│       │   │   ├── CorsProperties.java          # CORS 域名白名单
│       │   │   ├── AsyncConfig.java             # 异步线程池
│       │   │   └── ...                          # Jackson / MyBatis / OpenAPI
│       │   └── modules/                         # 业务模块（11 个）
│       │       ├── auth/                        # 认证（注册/登录/JWT/黑名单）
│       │       ├── user/                        # 用户资料与偏好
│       │       ├── job/                         # 职位查询与公司数据
│       │       ├── insight/                     # 市场洞察聚合
│       │       ├── diagnosis/                   # AI 诊断（核心模块）
│       │       │   ├── ai/                      # AI 网关 + 规则引擎
│       │       │   ├── controller/              # 诊断接口
│       │       │   ├── entity/                  # 任务/画像/报告/行动计划
│       │       │   ├── mapper/                  # 数据访问
│       │       │   ├── schedule/                # 180 天清理定时任务
│       │       │   └── service/                 # 诊断服务 + 事件监听
│       │       ├── favorite/                    # 收藏
│       │       ├── feedback/                    # 面试反馈
│       │       ├── compliance/                  # 合规展示策略
│       │       ├── metrics/                     # 指标采集与导出
│       │       ├── audit/                       # 审计日志
│       │       ├── meta/                        # 枚举元数据
│       │       └── system/                      # 健康检查
│       └── resources/
│           ├── application.yml                  # 主配置
│           ├── application-dev.yml              # 开发环境
│           ├── application-prod.yml             # 生产环境
│           └── db/migration/                    # 数据库迁移脚本
│
├── frontend/                   # 前端 Vue 3 项目
│   ├── package.json            # NPM 依赖
│   ├── pnpm-lock.yaml          # 依赖锁文件
│   ├── vite.config.js          # Vite 配置
│   ├── index.html              # 入口 HTML
│   ├── .env.example            # 环境变量模板
│   └── src/
│       ├── main.js             # 入口
│       ├── App.vue             # 根组件
│       ├── router/             # 路由与鉴权守卫
│       ├── store/              # Pinia 状态管理
│       ├── layouts/            # 主布局
│       ├── views/              # 页面组件（10 个视图）
│       ├── api/                # HTTP 客户端与接口层
│       └── styles/             # 全局样式
│
├── sql/                        # 数据库脚本
│   └── latest_vibe_coding.sql  # 完整建表 + Mock 数据
│
├── docs/                       # 项目文档
│   ├── architecture.md         # 架构设计
│   ├── api-spec.md             # API 规范
│   └── tech-stack.md           # 技术栈详情
│
├── PRD_职途罗盘.md             # 产品需求文档
├── LICENSE                     # MIT 许可证
└── .gitignore                  # Git 忽略规则
```

## 快速开始

### 前置依赖

| 依赖 | 版本要求 | 说明 |
|---|---|---|
| JDK | 17+ | 后端运行环境 |
| Maven | 3.8+ | 后端构建工具 |
| Node.js | 22+ | 前端运行环境 |
| pnpm | 9+ | 前端包管理器（也可用 npm） |
| MySQL | 8.0+ | 数据库 |
| Redis | 5.0+ | 缓存 |

### 1. 克隆项目

```bash
git clone https://github.com/你的用户名/job-compass.git
cd job-compass
```

### 2. 初始化数据库

```bash
# 登录 MySQL
mysql -u root -p

# 创建数据库并导入
CREATE DATABASE vibe_coding DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE vibe_coding;
SOURCE sql/latest_vibe_coding.sql;
```

导入后包含 15 张表和 80 条职位 Mock 数据，可直接运行体验。

### 3. 启动 Redis

```bash
# Linux / macOS
redis-server

# Windows（需提前安装 Redis）
redis-server.exe
```

默认端口 6379，无密码。

### 4. 启动后端

```bash
cd backend

# 方式一：Maven 命令行
mvn spring-boot:run

# 方式二：IDEA
# 打开 backend 目录，等待 Maven 依赖下载完成
# 运行 JobCompassApplication.java 主类
```

默认端口 `8080`，启动成功后可访问：
- 健康检查：`http://localhost:8080/api/v1/system/health`
- API 文档（dev 模式）：`http://localhost:8080/doc.html`

### 5. 启动前端

```bash
cd frontend

# 安装依赖
pnpm install
# 或 npm install

# 启动开发服务器
pnpm dev
# 或 npm run dev
```

默认访问 `http://localhost:5173`，前端会自动代理 `/api` 请求到后端 8080 端口。

### 6. 注册 / 登录

系统默认以 **mock 模式** 运行（无需配置 AI API Key），打开页面后先注册账号即可体验全部功能。

## 环境变量配置

后端所有配置均支持环境变量覆盖，默认值可直接运行。如需自定义，可参考以下模板：

### 后端环境变量（`backend/.env.example`）

```env
# 数据库
DB_URL=jdbc:mysql://localhost:3306/vibe_coding?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&useSSL=false
DB_USERNAME=root
DB_PASSWORD=your_mysql_password

# Redis
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=

# JWT
JWT_SECRET=change_me_to_a_strong_secret_32_chars
JWT_EXPIRE_SECONDS=86400
JWT_ISSUER=job-compass

# AI 网关（mock 模式无需配置）
AI_MODE=mock
AI_API_BASE_URL=https://api.example.com
AI_API_KEY=replace_with_real_key
AI_MODEL=your-model-name
```

### 前端环境变量（`frontend/.env.example`）

```env
VITE_PROXY_TARGET=http://localhost:8080
```

### AI 模式说明

| 模式 | 说明 | 适用场景 |
|---|---|---|
| `mock` | 本地规则引擎，无需外部 API | 本地开发 / 演示 |
| `remote` | 调用远程大模型 API | 生产部署 |

在 `application.yml` 中通过 `ai.mode` 或环境变量 `AI_MODE` 切换。

## API 文档

开发环境（`dev` profile）下，Knife4j API 文档默认启用：

- 地址：`http://localhost:8080/doc.html`
- 格式：OpenAPI 3.0
- 认证：在文档页面使用"授权"功能输入 Bearer Token

主要接口分组：

| 模块 | 前缀 | 说明 |
|---|---|---|
| auth | `/api/v1/auth` | 注册 / 登录 / 登出 |
| user | `/api/v1/user` | 个人资料 / 偏好设置 |
| job | `/api/v1/jobs` | 职位列表 / 详情 |
| insight | `/api/v1/insight` | 技能热度 / 薪资分布 / 岗位趋势 |
| diagnosis | `/api/v1/diagnosis` | 诊断任务 / 报告 / 行动计划 |
| favorite | `/api/v1/favorites` | 收藏管理 |
| compliance | `/api/v1/compliance` | 合规展示策略 |
| system | `/api/v1/system` | 健康检查 |

详细 API 规范请参考 [docs/api-spec.md](docs/api-spec.md)。

## 架构概览

系统采用前后端分离架构，后端按领域模块组织，前端按功能分层：

- **认证层**：Spring Security + JWT 无状态认证，Token 黑名单存 Redis，请求 ID 全链路追踪
- **业务层**：11 个独立模块，每个模块遵循 Controller → Service → Mapper 三层架构
- **AI 诊断**：事件驱动异步处理，Spring Event + @Async 解耦任务创建与执行，支持重试与超时降级
- **数据层**：MyBatis-Plus + MySQL，Redis 缓存热点数据，逻辑删除统一管控
- **前端**：Vue 3 Composition API + Pinia 状态管理，Axios 拦截器统一处理鉴权与错误

详细架构设计请参考 [docs/architecture.md](docs/architecture.md)。

## 数据库设计

系统共 15 张表，核心表包括：

| 表名 | 说明 |
|---|---|
| `t_user` | 用户信息 |
| `t_user_preference` | 用户求职偏好 |
| `t_company` | 公司信息 |
| `t_job` | 职位数据 |
| `t_job_skill` | 职位技能关联 |
| `t_skill_tag` | 技能标签 |
| `t_user_favorite_job` | 用户收藏 |
| `t_diagnosis_task` | 诊断任务（状态机） |
| `t_diagnosis_profile` | 岗位画像 |
| `t_diagnosis_report` | 诊断报告 |
| `t_action_plan_item` | 行动计划条目 |
| `t_interview_feedback` | 面试反馈 |
| `t_metric_event` | 指标事件 |
| `t_market_snapshot` | 市场快照 |
| `t_audit_log` | 审计日志 |

完整建表语句与初始数据见 [sql/latest_vibe_coding.sql](sql/latest_vibe_coding.sql)。

## 声明

- 本项目中的公司名称（阿里、腾讯、字节跳动等）和薪资数据仅供**演示用途**，均基于公开信息模拟生成，不构成任何商业承诺或评价
- AI 诊断结果仅供参考，不构成职业建议

## 许可证

本项目基于 [MIT License](LICENSE) 开源。

## 致谢

- [Spring Boot](https://spring.io/projects/spring-boot) - 后端框架
- [Vue.js](https://vuejs.org/) - 前端框架
- [Element Plus](https://element-plus.org/) - UI 组件库
- [ECharts](https://echarts.apache.org/) - 数据可视化
- [MyBatis-Plus](https://baomidou.com/) - ORM 增强
- [Knife4j](https://doc.xiaominfo.com/) - API 文档
