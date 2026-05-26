# 数据库脚本说明

本目录存放职途罗盘项目的数据库初始化脚本，用于本地开发、联调和演示环境快速准备数据。

## 文件说明

| 文件 | 说明 |
|---|---|
| `latest_vibe_coding.sql` | 完整建表语句与演示数据，包含用户、职位、技能标签、诊断报告、收藏、指标、审计等核心表 |

## 使用方式

```bash
mysql -u root -p
CREATE DATABASE vibe_coding DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE vibe_coding;
SOURCE sql/latest_vibe_coding.sql;
```

## 设计说明

- 数据库默认名称：`vibe_coding`。
- 字符集建议使用 `utf8mb4`，避免中文、特殊符号和 Emoji 存储异常。
- 脚本中的岗位、公司、薪资等内容仅用于项目演示和本地联调。
- 本项目不包含职位爬虫或采集逻辑，职位数据视为外部数据管道预处理后的结构化输入。

