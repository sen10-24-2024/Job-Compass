# backend（Spring Boot 3）

## 启动前准备

1. 配置环境变量（可参考 `.env.example`）。
2. 确保 MySQL 8.0 与 Redis 5.0 已启动。
3. 先执行 `sql/latest_vibe_coding.sql` 创建数据库并导入数据。

## 启动命令

```bash
mvn spring-boot:run
```

默认端口：`8080`

## 接口文档

- Knife4j: `http://localhost:8080/doc.html`
- 健康检查: `GET /api/v1/system/health`

## 目录结构

- `config`：框架配置（Security/MyBatis/OpenAPI）
- `common`：通用响应、异常处理
- `modules`：业务模块目录（auth/user/job/insight/diagnosis/...）

