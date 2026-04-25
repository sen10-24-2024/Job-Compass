# 职途罗盘 RESTful API 接口规范（P0）

## 1. 基础约定

### 1.1 基础路径

- Base URL: `/api/v1`
- 数据格式：`application/json; charset=utf-8`
- 时间格式：ISO-8601（示例：`2026-04-04T15:30:00+08:00`）

### 1.2 统一响应结构

```json
{
  "code": "0",
  "message": "OK",
  "data": {},
  "requestId": "d53f6f0a9b2448b6",
  "timestamp": "2026-04-04T15:30:00+08:00"
}
```

- `code`: 业务码（字符串）
- `message`: 可读消息
- `data`: 业务数据（对象/数组/分页对象）
- `requestId`: 请求追踪 ID

分页返回结构：

```json
{
  "list": [],
  "pageNo": 1,
  "pageSize": 20,
  "total": 120
}
```

## 2. 认证与授权

### 2.1 认证方案

- 认证方式：`JWT + Spring Security`
- 请求头：`Authorization: Bearer <access_token>`

### 2.2 接口鉴权规则

无需 JWT：

1. 注册、登录
2. 职位列表/职位详情
3. 市场洞察图表查询
4. 枚举与元数据接口
5. 合规展示模式读取接口

需要 JWT：

1. 个人信息与偏好
2. 收藏、诊断提交、诊断状态与报告、历史记录
3. 问卷反馈提交
4. 指标导出与合规配置修改（管理员角色）

## 3. 错误码规范

| 业务码 | HTTP 状态码 | 含义 |
|---|---|---|
| `0` | 200 | 成功 |
| `A0400` | 400 | 请求参数错误 |
| `A0401` | 401 | 未认证（缺少或无效 Token） |
| `A0403` | 403 | 无权限访问 |
| `A0404` | 404 | 资源不存在 |
| `A0409` | 409 | 资源冲突（如重复注册、重复收藏） |
| `A0429` | 429 | 请求过于频繁 |
| `B1001` | 422 | 业务校验失败（如简历文本过短） |
| `C2001` | 502 | 外部 AI 服务调用失败 |
| `C2002` | 504 | 外部 AI 服务超时 |
| `C2003` | 500 | 诊断任务执行失败 |
| `S5000` | 500 | 系统内部异常 |

## 4. 接口总览清单

| 模块 | 接口 | Method | 鉴权 | 说明 |
|---|---|---|---|---|
| Auth | `/auth/register` | POST | 否 | 用户注册 |
| Auth | `/auth/login` | POST | 否 | 用户登录 |
| Auth | `/auth/logout` | POST | 是 | 用户登出 |
| Auth | `/auth/me` | GET | 是 | 获取当前用户信息 |
| User | `/users/profile` | GET | 是 | 获取个人资料 |
| User | `/users/profile` | PUT | 是 | 更新个人资料 |
| User | `/users/preferences` | GET | 是 | 获取用户偏好 |
| User | `/users/preferences` | PUT | 是 | 更新用户偏好 |
| Meta | `/meta/enums` | GET | 否 | 枚举与筛选元数据 |
| Job | `/jobs` | GET | 否 | 职位列表检索与组合筛选 |
| Job | `/jobs/{jobId}` | GET | 否 | 职位详情 |
| Favorite | `/favorites/jobs/{jobId}` | POST | 是 | 收藏职位 |
| Favorite | `/favorites/jobs/{jobId}` | DELETE | 是 | 取消收藏 |
| Favorite | `/favorites/jobs` | GET | 是 | 收藏列表 |
| Insight | `/insights/skills-heat` | GET | 否 | 技能热度排行/趋势 |
| Insight | `/insights/salary-distribution` | GET | 否 | 薪资分布 |
| Insight | `/insights/job-trend` | GET | 否 | 岗位需求趋势 |
| Diagnosis | `/diagnosis/tasks` | POST | 是 | 提交诊断任务（含岗位画像提取+简历诊断） |
| Diagnosis | `/diagnosis/tasks/{taskNo}` | GET | 是 | 查询诊断任务状态 |
| Diagnosis | `/diagnosis/tasks/{taskNo}/cancel` | POST | 是 | 取消任务（未完成时） |
| Diagnosis | `/diagnosis/tasks/{taskNo}/retry` | POST | 是 | 失败任务重试 |
| Diagnosis | `/diagnosis/reports` | GET | 是 | 诊断历史列表 |
| Diagnosis | `/diagnosis/reports/{reportId}` | GET | 是 | 诊断报告详情 |
| Diagnosis | `/diagnosis/reports/{reportId}` | DELETE | 是 | 删除历史报告 |
| ActionPlan | `/diagnosis/reports/{reportId}/action-plan` | GET | 是 | 获取 7 天行动计划 |
| ActionPlan | `/diagnosis/reports/{reportId}/action-plan/{itemId}` | PATCH | 是 | 更新行动项状态 |
| Compliance | `/compliance/display-mode` | GET | 否 | 查询展示模式 |
| Compliance | `/compliance/display-mode` | PUT | 是（ADMIN） | 修改展示模式 |
| Metrics | `/metrics/diagnosis-completion` | GET | 是（ADMIN） | 诊断完成率统计 |
| Metrics | `/metrics/export` | GET | 是（ADMIN） | 验收指标导出 |
| Feedback | `/feedback/interview` | POST | 是 | 用户邀约变化问卷提交 |

## 5. 接口定义明细

## 5.1 Auth 模块

### 5.1.1 注册

- `POST /api/v1/auth/register`
- 鉴权：否

请求体：

```json
{
  "phone": "13800000000",
  "password": "P@ssw0rd!",
  "nickname": "小李",
  "agreePolicy": true
}
```

响应 `data`：

```json
{
  "userId": 10001
}
```

### 5.1.2 登录

- `POST /api/v1/auth/login`
- 鉴权：否

请求体：

```json
{
  "phone": "13800000000",
  "password": "P@ssw0rd!"
}
```

响应 `data`：

```json
{
  "accessToken": "jwt-token",
  "tokenType": "Bearer",
  "expiresIn": 86400,
  "userInfo": {
    "userId": 10001,
    "phone": "13800000000",
    "nickname": "小李"
  }
}
```

### 5.1.3 登出

- `POST /api/v1/auth/logout`
- 鉴权：是
- 请求参数：无
- 响应：成功即可（写入 JWT 黑名单）

### 5.1.4 当前用户信息

- `GET /api/v1/auth/me`
- 鉴权：是

响应 `data`：

```json
{
  "userId": 10001,
  "phone": "13800000000",
  "nickname": "小李",
  "careerStage": 1
}
```

## 5.2 用户模块

### 5.2.1 获取个人资料

- `GET /api/v1/users/profile`
- 鉴权：是

响应 `data`：`userId/nickname/avatarUrl/careerStage/currentCity`

### 5.2.2 更新个人资料

- `PUT /api/v1/users/profile`
- 鉴权：是

请求体字段：

- `nickname` `avatarUrl` `careerStage` `currentCity`

### 5.2.3 获取偏好

- `GET /api/v1/users/preferences`
- 鉴权：是

### 5.2.4 更新偏好

- `PUT /api/v1/users/preferences`
- 鉴权：是

请求体：

```json
{
  "preferredCities": ["上海", "杭州"],
  "preferredJobTypes": ["后端开发", "Java开发"],
  "expectedSalaryMin": 12000,
  "expectedSalaryMax": 18000,
  "preferredSkills": ["Java", "Spring Boot", "MySQL"]
}
```

## 5.3 职位数据中心模块

### 5.3.1 职位列表检索

- `GET /api/v1/jobs`
- 鉴权：否

Query 参数：

- `keyword`：关键词（职位名/技能）
- `city`
- `jobType`
- `experienceLevel`
- `salaryMin`
- `salaryMax`
- `pageNo`（默认 1）
- `pageSize`（默认 20）
- `sortBy`（`updatedAt/salary`）
- `sortOrder`（`asc/desc`）

响应 `data`：分页对象，`list` 元素包含：

- `jobId` `title` `companyName` `city` `salaryRange` `experienceLevel` `sourcePlatform` `updatedAt`

### 5.3.2 职位详情

- `GET /api/v1/jobs/{jobId}`
- 鉴权：否

响应 `data` 包含：

- 职位基础信息
- 技能标签
- `sourcePlatform` `sourceUrl`
- `fetchedAt` `updatedAt`
- 合规展示字段：`displayMode`、`isFullTextVisible`

## 5.4 收藏模块

### 5.4.1 收藏职位

- `POST /api/v1/favorites/jobs/{jobId}`
- 鉴权：是
- 请求参数：Path `jobId`

### 5.4.2 取消收藏

- `DELETE /api/v1/favorites/jobs/{jobId}`
- 鉴权：是

### 5.4.3 收藏列表

- `GET /api/v1/favorites/jobs`
- 鉴权：是
- Query：`pageNo/pageSize/sortBy/sortOrder`

## 5.5 市场洞察模块

### 5.5.1 技能热度

- `GET /api/v1/insights/skills-heat`
- 鉴权：否
- Query：`city/jobType/experienceLevel/timeRange`

响应 `data`：

```json
{
  "updatedAt": "2026-04-04T09:00:00+08:00",
  "items": [
    { "skillName": "Java", "heatValue": 98.2, "trend": [90, 92, 95, 98] }
  ]
}
```

### 5.5.2 薪资分布

- `GET /api/v1/insights/salary-distribution`
- 鉴权：否
- Query：`city/jobType/experienceLevel`

### 5.5.3 岗位需求趋势

- `GET /api/v1/insights/job-trend`
- 鉴权：否
- Query：`city/jobType/granularity(week|month)/timeRange`

## 5.6 AI 诊断模块（统一 P0-4 + P0-5）

### 5.6.1 提交诊断任务

- `POST /api/v1/diagnosis/tasks`
- 鉴权：是

请求体：

```json
{
  "jobId": 20001,
  "jdText": "可选：若未选择平台职位则传JD原文",
  "resumeText": "简历纯文本",
  "clientRequestId": "a9b5ff2d9c"
}
```

规则：

1. `jobId` 与 `jdText` 至少传一个。
2. `resumeText` 必填，且长度需达到最小阈值（防止空诊断）。
3. 任务创建后进入异步流程：`PENDING -> RUNNING -> SUCCESS/FAILED/TIMEOUT`。

响应 `data`：

```json
{
  "taskNo": "DG202604040001",
  "status": "PENDING",
  "estimatedWaitSeconds": 30
}
```

### 5.6.2 查询任务状态

- `GET /api/v1/diagnosis/tasks/{taskNo}`
- 鉴权：是

响应 `data`：

```json
{
  "taskNo": "DG202604040001",
  "status": "RUNNING",
  "currentStage": "PROFILE_EXTRACT",
  "progressPercent": 45,
  "reportId": null,
  "errorCode": null,
  "errorMessage": null
}
```

### 5.6.3 取消任务

- `POST /api/v1/diagnosis/tasks/{taskNo}/cancel`
- 鉴权：是
- 仅 `PENDING/RUNNING` 可取消。

### 5.6.4 重试任务

- `POST /api/v1/diagnosis/tasks/{taskNo}/retry`
- 鉴权：是
- 仅 `FAILED/TIMEOUT` 可重试。

## 5.7 报告与行动计划模块

### 5.7.1 历史报告列表

- `GET /api/v1/diagnosis/reports`
- 鉴权：是
- Query：`pageNo/pageSize/startDate/endDate/jobType`

### 5.7.2 报告详情

- `GET /api/v1/diagnosis/reports/{reportId}`
- 鉴权：是

响应 `data` 包含：

1. 多维评分（技能/经验/学历/综合）
2. 动态权重说明
3. 证据链三列映射（JD 要求 - 简历证据 - 缺口说明）
4. 缺口优先级列表
5. 行动计划摘要

### 5.7.3 删除报告

- `DELETE /api/v1/diagnosis/reports/{reportId}`
- 鉴权：是
- 逻辑删除，保留审计日志。

### 5.7.4 获取行动计划明细

- `GET /api/v1/diagnosis/reports/{reportId}/action-plan`
- 鉴权：是

### 5.7.5 更新行动项状态

- `PATCH /api/v1/diagnosis/reports/{reportId}/action-plan/{itemId}`
- 鉴权：是

请求体：

```json
{
  "status": 2
}
```

## 5.8 合规模块

### 5.8.1 查询展示模式

- `GET /api/v1/compliance/display-mode`
- 鉴权：否

响应 `data`：

```json
{
  "mode": "PRODUCTION",
  "allowSourceJump": true
}
```

### 5.8.2 修改展示模式（管理员）

- `PUT /api/v1/compliance/display-mode`
- 鉴权：是（ADMIN）

请求体：

```json
{
  "mode": "DEMO",
  "allowSourceJump": true
}
```

## 5.9 指标与反馈模块

### 5.9.1 面试邀约反馈提交

- `POST /api/v1/feedback/interview`
- 鉴权：是

请求体：

```json
{
  "reportId": 30001,
  "beforeInviteCount": 1,
  "afterInviteCount": 3,
  "feedbackNote": "补齐项目描述后收到更多面试邀约"
}
```

### 5.9.2 诊断完成率统计（管理员）

- `GET /api/v1/metrics/diagnosis-completion`
- 鉴权：是（ADMIN）
- Query：`startDate/endDate/granularity`

响应 `data`：

```json
{
  "submittedCount": 1200,
  "completedCount": 1160,
  "completionRate": 0.9667
}
```

### 5.9.3 验收指标导出（管理员）

- `GET /api/v1/metrics/export`
- 鉴权：是（ADMIN）
- Query：`startDate/endDate/format(csv|xlsx)`

## 6. 安全与幂等要求

1. 诊断提交接口建议支持 `clientRequestId` 幂等键，防止重复提交。
2. 所有写接口必须记录审计日志（用户ID、动作、结果、requestId）。
3. Token 失效或黑名单命中时，统一返回 `A0401`。
4. 对高频接口（登录、诊断提交）启用限流，超限返回 `A0429`。

## 7. 版本策略

1. 当前版本：`v1`。
2. 非兼容变更（字段删除、语义变更）须升级到 `v2`。
3. 兼容性新增（新增字段）可在 `v1` 内演进，前端按向后兼容方式处理。

