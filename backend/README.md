# Job Compass Backend

后端服务基于 Spring Boot 3 构建，负责账号认证、职位数据、市场洞察、收藏管理、AI 简历诊断、合规展示、指标采集等核心业务能力。

## 技术栈

| 技术 | 用途 |
|---|---|
| Spring Boot 3 | RESTful API 与业务服务 |
| Spring Security | 登录认证与接口鉴权 |
| JJWT | JWT 签发、解析与校验 |
| MyBatis-Plus | ORM、分页与基础 CRUD |
| MySQL 8 | 业务数据持久化 |
| Redis | 缓存、限流、Token 黑名单、任务状态 |
| Knife4j | OpenAPI 接口文档 |
| Spring RestClient | AI 网关 HTTP 调用 |

## 模块划分

| 模块 | 说明 |
|---|---|
| `auth` | 注册、登录、登出、JWT 签发、Token 黑名单 |
| `user` | 用户资料、求职偏好 |
| `job` | 职位检索、职位详情、公司数据 |
| `insight` | 技能热度、薪资分布、岗位趋势 |
| `diagnosis` | 诊断任务、岗位画像、简历评分、报告生成、行动计划 |
| `favorite` | 职位收藏与取消收藏 |
| `feedback` | 面试反馈与效果回收 |
| `compliance` | 展示模式与合规策略 |
| `metrics` | 指标事件与数据导出 |
| `audit` | 关键行为审计日志 |
| `system` | 健康检查 |

## 启动前准备

1. 启动 MySQL 8.0，并执行 `../sql/latest_vibe_coding.sql` 初始化数据库。
2. 启动 Redis，默认地址为 `localhost:6379`。
3. 如需覆盖默认配置，可参考 `.env.example` 设置数据库、Redis、JWT 和 AI 网关环境变量。

## 启动命令

```bash
mvn spring-boot:run
```

默认端口：`8080`

启动后可访问：

- 健康检查：`GET http://localhost:8080/api/v1/system/health`
- Knife4j 文档：`http://localhost:8080/doc.html`

## 关键设计

- **统一响应结构**：通过 `ApiResponse` 输出 `code`、`message`、`data`、`requestId`。
- **全局异常处理**：集中处理参数错误、鉴权失败、业务异常、AI 超时和系统异常。
- **JWT 无状态认证**：前后端分离场景下使用 Bearer Token，登出后写入 Redis 黑名单。
- **请求追踪**：通过 Request ID 串联接口日志，便于定位联调问题。
- **AI 任务异步化**：诊断流程通过任务状态承载，前端可轮询任务进度并获取最终报告。
- **演示友好**：`AI_MODE=mock` 时可不依赖真实大模型 API，便于本地展示完整流程。

## 配置说明

常用环境变量：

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
