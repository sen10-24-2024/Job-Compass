# 职途罗盘 系统架构设计（P0）

## 1. 架构目标与边界

### 1.1 目标

1. 支撑 P0 闭环：市场洞察 -> 岗位筛选 -> AI 诊断 -> 行动建议。
2. 保证“可解释诊断”能力：评分、证据链、缺口、行动计划可追溯。
3. 兼顾交付效率与扩展性：采用模块化单体，后续可平滑拆分服务。

### 1.2 边界

1. 本系统不负责职位采集爬虫，仅消费外部预导入职位数据。
2. P0-4（岗位画像提取）与 P0-5（简历诊断）在架构层统一为一个 AI 诊断模块。
3. Web 前后端分离，后端统一暴露 RESTful API。

## 2. 整体架构图

```mermaid
flowchart TB
    subgraph FE["表现层（Vue 3 + Element Plus + ECharts）"]
        A1["登录/注册页"]
        A2["市场洞察页"]
        A3["职位列表/详情页"]
        A4["AI 诊断输入与状态页"]
        A5["诊断报告页"]
        A6["收藏/历史/个人中心"]
    end

    subgraph BE["后端应用（Spring Boot 3）"]
        B1["Controller 层\nREST API + 参数校验"]
        B2["Service 层\n业务编排/事务/规则"]
        B3["DAO 层\nMyBatis-Plus + SQL"]
    end

    subgraph MOD["业务模块"]
        M1["Auth & User 模块"]
        M2["Job Data 模块"]
        M3["Insight 模块"]
        M4["AI Diagnosis 模块\n(合并 P0-4/P0-5)"]
        M5["Report & Action 模块"]
        M6["Favorite & History 模块"]
        M7["Compliance & Metrics 模块"]
    end

    subgraph INFRA["基础设施"]
        C1["MySQL 8.0"]
        C2["Redis 5.0"]
        C3["External LLM API"]
        C4["Knife4j API Docs"]
    end

    FE --> B1
    B1 --> B2
    B2 --> B3
    B2 --> MOD
    B3 --> C1
    B2 --> C2
    M4 --> C3
    B1 --> C4
```

## 3. 分层架构说明

### 3.1 表现层（Presentation）

1. Vue 3 页面与组件负责交互、表单校验、状态呈现。
2. 通过 Axios 调用后端 `/api/v1`，由拦截器统一注入 JWT。
3. 对诊断任务采用轮询机制展示阶段状态（排队中/分析中/生成中/完成）。

### 3.2 控制层（Controller）

1. 统一接收请求、参数校验、权限校验。
2. 统一响应结构和错误码输出，便于前端一致处理。
3. 保持薄控制器，业务逻辑下沉到 Service 层。

### 3.3 业务层（Service）

1. 实现核心业务规则与流程编排。
2. 处理事务边界、任务状态机、缓存读写策略。
3. 对 AI 诊断模块提供“提交任务 -> 查询状态 -> 获取报告”完整流程。

### 3.4 数据访问层（DAO）

1. MyBatis-Plus 承担通用 CRUD。
2. 复杂查询采用自定义 SQL（职位筛选、洞察聚合、历史检索）。
3. 结合合理索引与分页策略保证性能目标。

## 4. 前后端分离交互模式

```mermaid
sequenceDiagram
    participant U as User
    participant F as Frontend(Vue3)
    participant B as Backend(Spring Boot)
    participant R as Redis
    participant D as MySQL
    participant AI as External LLM API

    U->>F: 登录并发起诊断
    F->>B: POST /auth/login
    B->>D: 校验账号密码
    B-->>F: JWT

    F->>B: POST /diagnosis/tasks (JWT)
    B->>D: 创建诊断任务(PENDING)
    B->>R: 写入任务状态缓存
    B->>AI: 调用大模型(岗位画像提取 -> 简历评分)
    AI-->>B: 结构化诊断结果
    B->>D: 写入报告/行动计划
    B->>R: 更新任务状态完成

    loop 轮询状态
        F->>B: GET /diagnosis/tasks/{taskId}
        B->>R: 读任务状态
        B-->>F: 返回当前阶段
    end

    F->>B: GET /diagnosis/reports/{reportId}
    B->>D: 读取报告详情
    B-->>F: 报告(评分+证据链+行动计划)
```

## 5. 模块划分与职责

| 模块 | 职责 | 输入 | 输出 |
|---|---|---|---|
| Auth & User | 注册、登录、JWT 签发、个人资料与偏好维护 | 手机号/密码、用户资料请求 | token、用户信息、偏好信息 |
| Job Data | 职位检索、条件筛选、详情查看、来源与时间标记 | 检索条件、分页参数 | 职位列表、职位详情 |
| Insight | 技能热度、薪资分布、岗位趋势聚合分析 | 城市/岗位/经验/时间维度 | 图表数据结构 |
| AI Diagnosis（合并模块） | JD 画像提取 + 简历匹配诊断 + 动态权重评分 | JD 文本/岗位 ID、简历文本 | 任务状态、画像、评分、缺口项 |
| Report & Action | 证据链映射、缺口优先级、7 天行动计划生成与查询 | 诊断结果 | 报告详情、行动清单 |
| Favorite & History | 收藏岗位、历史报告检索、历史记录清理 | 用户操作请求 | 收藏列表、历史报告列表 |
| Compliance & Metrics | 双模展示开关、审计日志、诊断完成率与问卷指标 | 操作日志与业务事件 | 合规展示策略、验收指标报表 |

## 6. Redis 使用场景设计

| 场景 | Key 设计示例 | TTL | 说明 |
|---|---|---|---|
| 职位列表缓存 | `job:list:{hash}` | 5-10 分钟 | 缓存高频筛选结果，降低 DB 压力。 |
| 职位详情缓存 | `job:detail:{jobId}` | 10 分钟 | 降低详情页重复查询成本。 |
| 洞察图表缓存 | `insight:{type}:{hash}` | 15 分钟 | 图表聚合结果缓存。 |
| 诊断任务状态缓存 | `diag:task:{taskNo}` | 2 小时 | 加速状态轮询读取，状态最终以 MySQL 为准。 |
| 登录失败计数 | `auth:fail:{phone}` | 15 分钟 | 防暴力破解与风控。 |
| JWT 黑名单（登出） | `auth:jwt:blacklist:{jti}` | 与 token 剩余有效期一致 | 登出后立即失效控制。 |
| 限流计数 | `rate:{api}:{userId/ip}` | 秒级~分钟级 | 防止接口滥用。 |
| 验证码预留（P1） | `auth:captcha:{phone}` | 5 分钟 | 当前阶段预留，P1 接入短信验证码。 |

## 7. AI 诊断模块集成方案（统一 P0-4/P0-5）

### 7.1 统一流程

1. 创建诊断任务：保存用户输入（岗位 ID 或 JD 文本 + 简历文本），状态置为 `PENDING`。
2. 阶段一岗位画像提取：调用外部 LLM 抽取核心技能、硬性要求、软性偏好。
3. 阶段二简历诊断：基于阶段一画像进行动态权重评分（技能/经验/学历/综合）。
4. 阶段三报告生成：生成证据链映射、缺口优先级、7 天行动计划。
5. 结果持久化：写入诊断报告与行动计划，任务状态置为 `SUCCESS`。

### 7.2 外部模型调用策略

1. 通过 `AI Gateway` 封装 HTTP 调用，统一鉴权头、超时、重试、日志。
2. 失败重试策略：网络类错误可重试 1-2 次；业务错误直接失败并记录错误码。
3. 超时控制：单次调用建议 20-30 秒，整体诊断任务不超过 60 秒（P95 目标）。
4. 输出约束：要求模型返回结构化 JSON，服务端严格校验字段完整性后入库。

### 7.3 可靠性与幂等

1. 同一用户短时间重复提交相同输入时，通过请求哈希做幂等保护。
2. 任务状态机仅允许合法跃迁：`PENDING -> RUNNING -> SUCCESS/FAILED/TIMEOUT`。
3. 轮询接口优先读 Redis，回源 MySQL 做最终一致性兜底。

## 8. 合规与审计设计

1. 支持两种展示模式：
   - 演示模式：职位详情与报告可全量展示。
   - 生产模式：默认摘要展示，保留来源跳转或原文查看入口。
2. 关键行为审计：登录、诊断提交、报告删除、合规模式切换。
3. 简历原文保留 180 天，到期由定时任务清理；统计聚合数据可长期保留。

## 9. 演进路线（P1/P2 兼容）

1. 诊断任务从应用内异步执行演进到消息队列执行（提高并发与削峰能力）。
2. 诊断模块可独立拆分为 `ai-diagnosis-service`，通过事件或 API 与主系统解耦。
3. 洞察聚合可引入离线计算任务与物化表，提升大规模数据查询性能。

