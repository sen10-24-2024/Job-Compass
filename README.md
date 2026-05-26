# 职途罗盘 Job Compass

<p align="center">
  <strong>面向求职者的就业市场洞察与 AI 简历诊断系统</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-blue" alt="Java 17" />
  <img src="https://img.shields.io/badge/Spring_Boot-3.3.5-green" alt="Spring Boot 3.3.5" />
  <img src="https://img.shields.io/badge/Vue-3.5-brightgreen" alt="Vue 3" />
  <img src="https://img.shields.io/badge/Vite-5.4-646CFF" alt="Vite 5" />
  <img src="https://img.shields.io/badge/MySQL-8.0-orange" alt="MySQL 8.0" />
  <img src="https://img.shields.io/badge/Redis-5.0+-red" alt="Redis" />
  <img src="https://img.shields.io/badge/License-MIT-yellow" alt="MIT License" />
</p>

---

## 项目概述

职途罗盘是一个围绕“看清市场 - 定位岗位 - 诊断差距 - 输出行动计划”构建的全栈 Web 项目。系统面向应届生和初级求职者，提供就业市场数据看板、职位检索收藏、AI 简历诊断、诊断历史与行动计划等能力，帮助用户把零散的岗位信息转化为可执行的求职策略。

项目采用前后端分离架构：前端基于 Vue 3、Vite、Element Plus、ECharts 构建数据看板与业务交互；后端基于 Spring Boot 3、Spring Security、MyBatis-Plus、MySQL、Redis 构建 RESTful API、鉴权、缓存、异步诊断任务和合规展示策略。

## 面试官快速看点

- **完整业务闭环**：从市场洞察、职位筛选、收藏管理到 AI 简历诊断和 7 天行动计划，覆盖求职场景的核心路径。
- **前端工程化能力**：Vue 3 组合式 API、Pinia 状态管理、Vue Router 鉴权守卫、Axios 拦截器、ECharts 图表联动、Vite 代理联调。
- **后端基础能力**：Spring Boot 3 分层架构、JWT 登录鉴权、Redis 黑名单与限流、MyBatis-Plus 数据访问、统一响应与全局异常处理。
- **异步任务设计**：诊断任务采用状态机与异步处理模型，支持任务提交、状态轮询、报告查询、失败兜底和历史记录。
- **工程文档完整**：包含架构设计、API 规范、技术选型、PRD 与数据库脚本，便于快速理解项目边界和实现思路。
- **本地演示友好**：默认支持 mock AI 模式，无需配置真实大模型 API Key 即可跑通核心交互。

## 核心功能

| 模块 | 功能说明 |
|---|---|
| 账号体系 | 注册、登录、登出、当前用户信息、JWT 鉴权与 Token 黑名单 |
| 市场洞察 | 技能热度排行、薪资分布、岗位趋势曲线，支持城市、岗位、经验维度筛选 |
| 职位中心 | 职位列表、组合筛选、职位详情、来源信息展示 |
| 收藏管理 | 收藏 / 取消收藏职位，分页查看收藏列表 |
| AI 简历诊断 | 基于目标岗位和简历文本生成匹配评分、差距分析、证据链和行动计划 |
| 诊断历史 | 查询历史诊断报告，支持报告详情回看 |
| 合规展示 | 演示 / 生产展示模式，控制职位与报告内容的展示粒度 |
| 指标与审计 | 诊断完成率、用户反馈、关键行为审计与请求追踪 |

## 技术栈

### 前端

| 技术 | 版本 | 用途 |
|---|---|---|
| Vue | 3.5.x | 页面与组件开发 |
| Vite | 5.4.x | 本地开发与构建 |
| Element Plus | 2.9.x | 中后台 UI 组件 |
| ECharts | 5.5.x | 市场洞察图表 |
| Pinia | 2.2.x | 用户态与业务状态管理 |
| Vue Router | 4.5.x | 页面路由与登录守卫 |
| Axios | 1.7.x | HTTP 请求封装与拦截 |

### 后端

| 技术 | 版本 | 用途 |
|---|---|---|
| Java | 17 | 后端运行环境 |
| Spring Boot | 3.3.5 | RESTful API 与业务服务 |
| Spring Security | 6.x | 登录认证与接口鉴权 |
| MyBatis-Plus | 3.5.8 | ORM 与分页查询 |
| MySQL | 8.0+ | 关系型数据存储 |
| Redis | 5.0+ | 缓存、限流、Token 黑名单 |
| JJWT | 0.12.6 | JWT 签发与校验 |
| Knife4j | 4.5.0 | OpenAPI 接口文档 |
| Apache POI | 5.2.5 | 指标数据导出 |
| Spring RestClient | Spring 6.x | AI 网关 HTTP 客户端 |

## 系统架构

```mermaid
flowchart LR
    U["用户"] --> FE["Vue 3 前端"]
    FE --> API["Spring Boot REST API"]
    API --> AUTH["Spring Security + JWT"]
    API --> SERVICE["业务服务层"]
    SERVICE --> MYSQL["MySQL 8.0"]
    SERVICE --> REDIS["Redis"]
    SERVICE --> AI["AI Gateway / Mock Rule Engine"]
    API --> DOC["Knife4j API Docs"]
```

后端按领域模块组织，核心目录包括 `auth`、`user`、`job`、`insight`、`diagnosis`、`favorite`、`compliance`、`metrics`、`audit` 等。前端按 `api`、`router`、`store`、`layouts`、`views`、`styles` 分层，便于维护页面、请求、状态和路由鉴权逻辑。

## 项目结构

```text
job-compass/
├── backend/                    # Spring Boot 3 后端服务
│   ├── src/main/java/           # Java 业务代码
│   ├── src/main/resources/      # 应用配置与数据库迁移脚本
│   ├── pom.xml                  # Maven 依赖
│   └── README.md                # 后端启动与模块说明
├── frontend/                   # Vue 3 + Vite 前端应用
│   ├── src/api/                 # Axios 请求层
│   ├── src/router/              # 路由与登录守卫
│   ├── src/store/               # Pinia 状态管理
│   ├── src/views/               # 页面级组件
│   ├── package.json             # 前端依赖与脚本
│   └── README.md                # 前端启动与目录说明
├── docs/                       # 架构、API、技术选型文档
├── sql/                        # 数据库建表与演示数据脚本
├── PRD_职途罗盘.md             # 产品需求文档
├── LICENSE                     # MIT 许可证
└── README.md                   # 项目总览
```

## 快速开始

### 环境要求

| 依赖 | 版本建议 |
|---|---|
| JDK | 17+ |
| Maven | 3.8+ |
| Node.js | 22+ |
| pnpm | 9+ |
| MySQL | 8.0+ |
| Redis | 5.0+ |

### 1. 初始化数据库

```bash
mysql -u root -p
CREATE DATABASE vibe_coding DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE vibe_coding;
SOURCE sql/latest_vibe_coding.sql;
```

脚本包含完整表结构与演示数据，可用于本地联调和项目演示。

### 2. 启动 Redis

```bash
redis-server
```

默认连接 `localhost:6379`。

### 3. 启动后端

```bash
cd backend
mvn spring-boot:run
```

默认端口为 `8080`。启动后可访问：

- 健康检查：`http://localhost:8080/api/v1/system/health`
- API 文档：`http://localhost:8080/doc.html`

### 4. 启动前端

```bash
cd frontend
pnpm install
pnpm dev
```

默认访问 `http://localhost:5173`。前端通过 Vite 代理将 `/api` 请求转发到后端 `8080` 端口。

### 5. 体验核心链路

1. 注册并登录账号。
2. 在市场洞察页查看技能热度、薪资分布和岗位趋势。
3. 在职位中心筛选目标岗位并查看详情。
4. 发起 AI 简历诊断，等待任务完成。
5. 查看诊断报告、证据链和 7 天行动计划。

## 环境变量

后端默认配置可直接本地运行，也支持通过环境变量覆盖。参考文件：`backend/.env.example`。

```env
DB_URL=jdbc:mysql://localhost:3306/vibe_coding?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&useSSL=false
DB_USERNAME=root
DB_PASSWORD=your_mysql_password

REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=

JWT_SECRET=change_me_to_a_strong_secret_32_chars
JWT_EXPIRE_SECONDS=86400
JWT_ISSUER=job-compass

AI_MODE=mock
AI_API_BASE_URL=https://api.example.com
AI_API_KEY=replace_with_real_key
AI_MODEL=your-model-name
```

前端代理配置参考 `frontend/.env.example`：

```env
VITE_PROXY_TARGET=http://localhost:8080
```

## API 文档

开发环境默认启用 Knife4j：

- 本地地址：`http://localhost:8080/doc.html`
- 接口前缀：`/api/v1`
- 认证方式：`Authorization: Bearer <token>`

主要接口分组：

| 模块 | 前缀 | 说明 |
|---|---|---|
| Auth | `/api/v1/auth` | 注册、登录、登出、当前用户 |
| User | `/api/v1/users` | 用户资料与求职偏好 |
| Job | `/api/v1/jobs` | 职位列表与职位详情 |
| Insight | `/api/v1/insights` | 市场洞察图表数据 |
| Diagnosis | `/api/v1/diagnosis` | 诊断任务、报告、行动计划 |
| Favorite | `/api/v1/favorites` | 职位收藏 |
| Compliance | `/api/v1/compliance` | 展示模式与合规策略 |
| Metrics | `/api/v1/metrics` | 指标统计与导出 |

更完整的接口说明见 [docs/api-spec.md](docs/api-spec.md)。

## 设计亮点

- **状态机式诊断任务**：将诊断流程拆分为 `PENDING -> RUNNING -> SUCCESS/FAILED/TIMEOUT`，前端通过轮询展示任务进度。
- **统一响应与异常处理**：后端输出标准响应结构，前端通过 Axios 拦截器统一处理鉴权失效和业务错误。
- **可降级 AI 网关**：通过 `AI_MODE=mock` 保证本地演示可用，通过 `remote` 模式预留真实大模型接入。
- **缓存与安全结合**：Redis 同时承担热点缓存、任务状态、登录失败计数、接口限流与 JWT 黑名单。
- **合规意识**：对职位详情、诊断报告、简历原文保留周期和展示模式进行设计，避免只关注功能实现而忽视数据边界。

## 文档索引

- [系统架构设计](docs/architecture.md)
- [RESTful API 接口规范](docs/api-spec.md)
- [技术选型报告](docs/tech-stack.md)
- [产品需求文档](PRD_职途罗盘.md)
- [数据库脚本说明](sql/README.md)

## 数据说明

本项目使用的公司、岗位、薪资等数据仅用于学习、演示和本地联调，均为模拟数据或基于公开信息整理生成，不构成商业承诺或招聘建议。AI 诊断结果仅作为求职准备参考。

## 许可证

本项目基于 [MIT License](LICENSE) 开源。
