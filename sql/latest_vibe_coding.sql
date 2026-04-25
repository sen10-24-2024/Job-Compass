/*
 Navicat Premium Dump SQL

 Source Server         : formal-project
 Source Server Type    : MySQL
 Source Server Version : 90200 (9.2.0)
 Source Host           : localhost:3306
 Source Schema         : vibe_coding

 Target Server Type    : MySQL
 Target Server Version : 90200 (9.2.0)
 File Encoding         : 65001

 Date: 24/04/2026 09:54:30
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for t_action_plan_item
-- ----------------------------
DROP TABLE IF EXISTS `t_action_plan_item`;
CREATE TABLE `t_action_plan_item`  (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '行动项ID',
  `report_id` bigint UNSIGNED NOT NULL COMMENT '诊断报告ID',
  `user_id` bigint UNSIGNED NOT NULL COMMENT '用户ID',
  `day_no` tinyint NOT NULL COMMENT '计划日（1-7）',
  `priority_level` tinyint NOT NULL COMMENT '优先级：1高 2中 3低',
  `task_title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '行动项标题',
  `task_detail` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '行动项说明',
  `estimated_minutes` int NULL DEFAULT NULL COMMENT '预计投入分钟数',
  `evidence_ref` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '关联证据链键',
  `acceptance_criteria` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '完成判定标准',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '执行状态：0待办 1进行中 2已完成',
  `sort_order` int NOT NULL DEFAULT 0 COMMENT '排序值',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_action_report_day`(`report_id` ASC, `day_no` ASC) USING BTREE,
  INDEX `idx_action_user_status`(`user_id` ASC, `status` ASC) USING BTREE,
  INDEX `idx_action_priority`(`priority_level` ASC) USING BTREE,
  CONSTRAINT `fk_action_report_id` FOREIGN KEY (`report_id`) REFERENCES `t_diagnosis_report` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_action_user_id` FOREIGN KEY (`user_id`) REFERENCES `t_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 15 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '7天行动计划明细表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of t_action_plan_item
-- ----------------------------
INSERT INTO `t_action_plan_item` VALUES (1, 1, 3, 1, 1, 'Day1 - 优化简历结构', '补充核心项目成果、量化指标和技术决策过程。（建议完成并复盘）', 120, 'DAY-1', '产出可验证内容并更新简历对应模块', 2, 1, '2026-04-08 11:49:20', '2026-04-08 11:49:20');
INSERT INTO `t_action_plan_item` VALUES (2, 1, 3, 2, 1, 'Day2 - 优化简历结构', '补充核心项目成果、量化指标和技术决策过程。（建议完成并复盘）', 120, 'DAY-2', '产出可验证内容并更新简历对应模块', 0, 2, '2026-04-08 11:49:20', '2026-04-08 11:49:20');
INSERT INTO `t_action_plan_item` VALUES (3, 1, 3, 3, 2, 'Day3 - 优化简历结构', '补充核心项目成果、量化指标和技术决策过程。（建议完成并复盘）', 90, 'DAY-3', '产出可验证内容并更新简历对应模块', 0, 3, '2026-04-08 11:49:20', '2026-04-08 11:49:20');
INSERT INTO `t_action_plan_item` VALUES (4, 1, 3, 4, 2, 'Day4 - 优化简历结构', '补充核心项目成果、量化指标和技术决策过程。（建议完成并复盘）', 90, 'DAY-4', '产出可验证内容并更新简历对应模块', 0, 4, '2026-04-08 11:49:20', '2026-04-08 11:49:20');
INSERT INTO `t_action_plan_item` VALUES (5, 1, 3, 5, 2, 'Day5 - 优化简历结构', '补充核心项目成果、量化指标和技术决策过程。（建议完成并复盘）', 90, 'DAY-5', '产出可验证内容并更新简历对应模块', 0, 5, '2026-04-08 11:49:20', '2026-04-08 11:49:20');
INSERT INTO `t_action_plan_item` VALUES (6, 1, 3, 6, 3, 'Day6 - 优化简历结构', '补充核心项目成果、量化指标和技术决策过程。（建议完成并复盘）', 90, 'DAY-6', '产出可验证内容并更新简历对应模块', 0, 6, '2026-04-08 11:49:20', '2026-04-08 11:49:20');
INSERT INTO `t_action_plan_item` VALUES (7, 1, 3, 7, 3, 'Day7 - 优化简历结构', '补充核心项目成果、量化指标和技术决策过程。（建议完成并复盘）', 90, 'DAY-7', '产出可验证内容并更新简历对应模块', 0, 7, '2026-04-08 11:49:20', '2026-04-08 11:49:20');
INSERT INTO `t_action_plan_item` VALUES (8, 2, 7, 1, 1, 'Day1 - 优化简历结构', '补充核心项目成果、量化指标和技术决策过程。（建议完成并复盘）', 120, 'DAY-1', '产出可验证内容并更新简历对应模块', 2, 1, '2026-04-08 11:55:50', '2026-04-08 11:55:50');
INSERT INTO `t_action_plan_item` VALUES (9, 2, 7, 2, 1, 'Day2 - 优化简历结构', '补充核心项目成果、量化指标和技术决策过程。（建议完成并复盘）', 120, 'DAY-2', '产出可验证内容并更新简历对应模块', 0, 2, '2026-04-08 11:55:50', '2026-04-08 11:55:50');
INSERT INTO `t_action_plan_item` VALUES (10, 2, 7, 3, 2, 'Day3 - 优化简历结构', '补充核心项目成果、量化指标和技术决策过程。（建议完成并复盘）', 90, 'DAY-3', '产出可验证内容并更新简历对应模块', 0, 3, '2026-04-08 11:55:50', '2026-04-08 11:55:50');
INSERT INTO `t_action_plan_item` VALUES (11, 2, 7, 4, 2, 'Day4 - 优化简历结构', '补充核心项目成果、量化指标和技术决策过程。（建议完成并复盘）', 90, 'DAY-4', '产出可验证内容并更新简历对应模块', 0, 4, '2026-04-08 11:55:50', '2026-04-08 11:55:50');
INSERT INTO `t_action_plan_item` VALUES (12, 2, 7, 5, 2, 'Day5 - 优化简历结构', '补充核心项目成果、量化指标和技术决策过程。（建议完成并复盘）', 90, 'DAY-5', '产出可验证内容并更新简历对应模块', 0, 5, '2026-04-08 11:55:50', '2026-04-08 11:55:50');
INSERT INTO `t_action_plan_item` VALUES (13, 2, 7, 6, 3, 'Day6 - 优化简历结构', '补充核心项目成果、量化指标和技术决策过程。（建议完成并复盘）', 90, 'DAY-6', '产出可验证内容并更新简历对应模块', 0, 6, '2026-04-08 11:55:50', '2026-04-08 11:55:50');
INSERT INTO `t_action_plan_item` VALUES (14, 2, 7, 7, 3, 'Day7 - 优化简历结构', '补充核心项目成果、量化指标和技术决策过程。（建议完成并复盘）', 90, 'DAY-7', '产出可验证内容并更新简历对应模块', 0, 7, '2026-04-08 11:55:50', '2026-04-08 11:55:50');

-- ----------------------------
-- Table structure for t_audit_log
-- ----------------------------
DROP TABLE IF EXISTS `t_audit_log`;
CREATE TABLE `t_audit_log`  (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `user_id` bigint UNSIGNED NULL DEFAULT NULL COMMENT '操作者用户ID',
  `action_type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '操作类型（LOGIN/DIAGNOSIS_SUBMIT/REPORT_DELETE等）',
  `target_type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '目标对象类型',
  `target_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '目标对象ID',
  `request_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '请求追踪ID',
  `ip_address` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '请求IP',
  `user_agent` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户端UA',
  `result_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '执行结果码',
  `detail_json` json NULL COMMENT '扩展详情',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '记录时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_audit_user_time`(`user_id` ASC, `created_at` ASC) USING BTREE,
  INDEX `idx_audit_action_time`(`action_type` ASC, `created_at` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '关键行为审计日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of t_audit_log
-- ----------------------------

-- ----------------------------
-- Table structure for t_company
-- ----------------------------
DROP TABLE IF EXISTS `t_company`;
CREATE TABLE `t_company`  (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '公司ID',
  `company_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '公司名称',
  `short_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '公司简称',
  `industry` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '行业',
  `company_size` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '公司规模（人数区间）',
  `financing_stage` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '融资阶段',
  `official_website` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '官网地址',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '公司简介',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_company_industry`(`industry` ASC) USING BTREE,
  INDEX `idx_company_name`(`company_name` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 21 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '公司信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of t_company
-- ----------------------------
INSERT INTO `t_company` VALUES (1, '阿里巴巴集团', '阿里', '互联网', '10000人以上', '已上市', 'https://www.alibaba.com', '全球领先的互联网科技公司，业务涵盖电商、云计算、数字媒体等', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_company` VALUES (2, '腾讯科技（深圳）有限公司', '腾讯', '互联网', '10000人以上', '已上市', 'https://www.tencent.com', '中国最大的互联网综合服务提供商之一，业务覆盖社交、游戏、金融科技等', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_company` VALUES (3, '北京字节跳动科技有限公司', '字节跳动', '互联网', '10000人以上', '未融资', 'https://www.bytedance.com', '全球领先的数字化信息服务企业，旗下产品包括抖音、今日头条等', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_company` VALUES (4, '美团', '美团', '互联网', '10000人以上', '已上市', 'https://www.meituan.com', '中国领先的生活服务电子商务平台，涵盖餐饮、外卖、酒店旅游等', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_company` VALUES (5, '华为技术有限公司', '华为', '通信', '10000人以上', '不需要融资', 'https://www.huawei.com', '全球领先的ICT基础设施和智能终端提供商', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_company` VALUES (6, '百度在线网络技术（北京）有限公司', '百度', '互联网', '10000人以上', '已上市', 'https://www.baidu.com', '全球最大的中文搜索引擎和人工智能技术公司', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_company` VALUES (7, '京东集团股份有限公司', '京东', '电商', '10000人以上', '已上市', 'https://www.jd.com', '中国领先的技术驱动型电商和零售基础设施服务商', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_company` VALUES (8, '网易（杭州）网络有限公司', '网易', '互联网', '10000人以上', '已上市', 'https://www.163.com', '中国领先的互联网技术公司，涵盖游戏、教育、音乐等业务', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_company` VALUES (9, '深圳市大疆创新科技有限公司', '大疆', '智能硬件', '500-999人', '不需要融资', 'https://www.dji.com', '全球领先的无人机及智能影像技术公司', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_company` VALUES (10, '商汤科技', '商汤', '人工智能', '1000-9999人', 'D轮及以上', 'https://www.sensetime.com', '亚洲领先的人工智能软件公司，专注于计算机视觉和深度学习', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_company` VALUES (11, '上海浦东发展银行股份有限公司', '浦发银行', '金融', '10000人以上', '已上市', 'https://www.spdb.com.cn', '全国性股份制商业银行，积极推进数字化转型', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_company` VALUES (12, '小米科技有限责任公司', '小米', '智能硬件', '10000人以上', '已上市', 'https://www.mi.com', '全球领先的智能手机和IoT平台公司', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_company` VALUES (13, 'OPPO广东移动通信有限公司', 'OPPO', '智能硬件', '10000人以上', '不需要融资', 'https://www.oppo.com', '全球领先的智能终端制造商和移动互联网服务提供商', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_company` VALUES (14, '上海哔哩哔哩科技有限公司', 'B站', '互联网', '1000-9999人', '已上市', 'https://www.bilibili.com', '中国年轻世代高度聚集的文化社区和视频平台', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_company` VALUES (15, '拼多多', '拼多多', '电商', '10000人以上', '已上市', 'https://www.pinduoduo.com', '中国领先的农业和日用品电商平台', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_company` VALUES (16, '携程计算机技术（上海）有限公司', '携程', '互联网', '1000-9999人', '已上市', 'https://www.ctrip.com', '全球领先的一站式旅行服务平台', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_company` VALUES (17, '杭州微医集团有限公司', '微医', '医疗健康', '500-999人', 'D轮及以上', 'https://www.guahao.com', '中国领先的数字化医疗健康服务平台', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_company` VALUES (18, '深圳市优必选科技股份有限公司', '优必选', '人工智能', '500-999人', '已上市', 'https://www.ubtrobot.com', '全球领先的智能机器人企业', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_company` VALUES (19, '广州小鹏汽车科技有限公司', '小鹏汽车', '新能源汽车', '1000-9999人', '已上市', 'https://www.xiaopeng.com', '中国领先的智能电动汽车设计及制造商', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_company` VALUES (20, '北京第四范式科技有限公司', '第四范式', '人工智能', '500-999人', 'D轮及以上', 'https://www.4paradigm.com', '企业级AI转型赋能平台，专注于AI决策', '2026-04-24 09:53:43', '2026-04-24 09:53:43');

-- ----------------------------
-- Table structure for t_diagnosis_profile
-- ----------------------------
DROP TABLE IF EXISTS `t_diagnosis_profile`;
CREATE TABLE `t_diagnosis_profile`  (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '画像ID',
  `task_id` bigint UNSIGNED NOT NULL COMMENT '诊断任务ID',
  `core_skills_json` json NULL COMMENT '核心技能列表',
  `hard_requirements_json` json NULL COMMENT '硬性要求列表',
  `soft_preferences_json` json NULL COMMENT '软性偏好列表',
  `dynamic_weights_json` json NULL COMMENT '动态权重配置',
  `raw_response_json` json NULL COMMENT '画像阶段模型原始返回',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_diag_profile_task_id`(`task_id` ASC) USING BTREE,
  CONSTRAINT `fk_diag_profile_task_id` FOREIGN KEY (`task_id`) REFERENCES `t_diagnosis_task` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '诊断任务岗位画像结果表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of t_diagnosis_profile
-- ----------------------------
INSERT INTO `t_diagnosis_profile` VALUES (1, 1, '[\"Java\", \"MySQL\", \"Redis\", \"Spring\", \"Spring Boot\"]', '[]', '[]', '{\"skill\": 0.45, \"project\": 0.15, \"education\": 0.15, \"experience\": 0.25}', '{\"resumeLength\": 72, \"coreSkillCount\": 5, \"detectedJobType\": \"Java后端\"}', '2026-04-08 11:49:20', '2026-04-08 11:49:20');
INSERT INTO `t_diagnosis_profile` VALUES (2, 4, '[\"Java\", \"MySQL\", \"Redis\", \"Spring\", \"Spring Boot\"]', '[]', '[]', '{\"skill\": 0.45, \"project\": 0.15, \"education\": 0.15, \"experience\": 0.25}', '{\"resumeLength\": 72, \"coreSkillCount\": 5, \"detectedJobType\": \"Java后端\"}', '2026-04-08 11:55:50', '2026-04-08 11:55:50');

-- ----------------------------
-- Table structure for t_diagnosis_report
-- ----------------------------
DROP TABLE IF EXISTS `t_diagnosis_report`;
CREATE TABLE `t_diagnosis_report`  (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '报告ID',
  `task_id` bigint UNSIGNED NOT NULL COMMENT '关联任务ID',
  `user_id` bigint UNSIGNED NOT NULL COMMENT '用户ID',
  `job_id` bigint UNSIGNED NULL DEFAULT NULL COMMENT '目标职位ID',
  `overall_score` decimal(5, 2) NULL DEFAULT NULL COMMENT '综合匹配分',
  `skill_score` decimal(5, 2) NULL DEFAULT NULL COMMENT '技能匹配分',
  `experience_score` decimal(5, 2) NULL DEFAULT NULL COMMENT '经验匹配分',
  `education_score` decimal(5, 2) NULL DEFAULT NULL COMMENT '学历匹配分',
  `project_score` decimal(5, 2) NULL DEFAULT NULL COMMENT '项目经历匹配分',
  `match_level` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '匹配等级（HIGH/MEDIUM/LOW）',
  `summary_text` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '报告结论摘要',
  `evidence_chain_json` json NULL COMMENT '三列证据链映射',
  `gap_items_json` json NULL COMMENT '缺口项清单（含优先级）',
  `recommendation_json` json NULL COMMENT '建议清单（含可执行路径）',
  `raw_response_json` json NULL COMMENT '模型原始输出（脱敏）',
  `generated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '报告生成时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除：0未删 1已删',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_diag_report_task_id`(`task_id` ASC) USING BTREE,
  INDEX `idx_diag_report_user_time`(`user_id` ASC, `generated_at` ASC) USING BTREE,
  INDEX `idx_diag_report_job`(`job_id` ASC) USING BTREE,
  INDEX `idx_diag_report_user_deleted_time`(`user_id` ASC, `is_deleted` ASC, `generated_at` ASC) USING BTREE,
  CONSTRAINT `fk_diag_report_job_id` FOREIGN KEY (`job_id`) REFERENCES `t_job` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_diag_report_task_id` FOREIGN KEY (`task_id`) REFERENCES `t_diagnosis_task` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_diag_report_user_id` FOREIGN KEY (`user_id`) REFERENCES `t_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '诊断报告表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of t_diagnosis_report
-- ----------------------------
INSERT INTO `t_diagnosis_report` VALUES (1, 1, 3, NULL, 81.25, 100.00, 70.00, 75.00, 50.00, 'HIGH', '匹配度81.25，匹配等级HIGH。已覆盖核心技能 5/5。', '[{\"evidenceKey\": \"EV1\", \"jdRequirement\": \"掌握 Java\", \"gapDescription\": \"已满足\", \"resumeEvidence\": \"简历中提及了 Java\"}, {\"evidenceKey\": \"EV2\", \"jdRequirement\": \"掌握 MySQL\", \"gapDescription\": \"已满足\", \"resumeEvidence\": \"简历中提及了 MySQL\"}, {\"evidenceKey\": \"EV3\", \"jdRequirement\": \"掌握 Redis\", \"gapDescription\": \"已满足\", \"resumeEvidence\": \"简历中提及了 Redis\"}, {\"evidenceKey\": \"EV4\", \"jdRequirement\": \"掌握 Spring\", \"gapDescription\": \"已满足\", \"resumeEvidence\": \"简历中提及了 Spring\"}, {\"evidenceKey\": \"EV5\", \"jdRequirement\": \"掌握 Spring Boot\", \"gapDescription\": \"已满足\", \"resumeEvidence\": \"简历中提及了 Spring Boot\"}]', '[]', '[{\"title\": \"优化简历结构\", \"detail\": \"补充核心项目成果、量化指标和技术决策过程。\", \"priorityLevel\": 2}]', '{\"matchLevel\": \"HIGH\", \"coreSkillCount\": 5, \"matchedSkillCount\": 5}', '2026-04-08 11:49:21', '2026-04-08 11:49:20', '2026-04-08 11:49:20', 0);
INSERT INTO `t_diagnosis_report` VALUES (2, 4, 7, NULL, 81.25, 100.00, 70.00, 75.00, 50.00, 'HIGH', '匹配度81.25，匹配等级HIGH。已覆盖核心技能 5/5。', '[{\"evidenceKey\": \"EV1\", \"jdRequirement\": \"掌握 Java\", \"gapDescription\": \"已满足\", \"resumeEvidence\": \"简历中提及了 Java\"}, {\"evidenceKey\": \"EV2\", \"jdRequirement\": \"掌握 MySQL\", \"gapDescription\": \"已满足\", \"resumeEvidence\": \"简历中提及了 MySQL\"}, {\"evidenceKey\": \"EV3\", \"jdRequirement\": \"掌握 Redis\", \"gapDescription\": \"已满足\", \"resumeEvidence\": \"简历中提及了 Redis\"}, {\"evidenceKey\": \"EV4\", \"jdRequirement\": \"掌握 Spring\", \"gapDescription\": \"已满足\", \"resumeEvidence\": \"简历中提及了 Spring\"}, {\"evidenceKey\": \"EV5\", \"jdRequirement\": \"掌握 Spring Boot\", \"gapDescription\": \"已满足\", \"resumeEvidence\": \"简历中提及了 Spring Boot\"}]', '[]', '[{\"title\": \"优化简历结构\", \"detail\": \"补充核心项目成果、量化指标和技术决策过程。\", \"priorityLevel\": 2}]', '{\"matchLevel\": \"HIGH\", \"coreSkillCount\": 5, \"matchedSkillCount\": 5}', '2026-04-08 11:55:51', '2026-04-08 11:55:50', '2026-04-08 11:55:50', 0);

-- ----------------------------
-- Table structure for t_diagnosis_task
-- ----------------------------
DROP TABLE IF EXISTS `t_diagnosis_task`;
CREATE TABLE `t_diagnosis_task`  (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `task_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '任务编号（对外可见）',
  `user_id` bigint UNSIGNED NOT NULL COMMENT '用户ID',
  `target_job_id` bigint UNSIGNED NULL DEFAULT NULL COMMENT '目标职位ID（从职位详情发起时存在）',
  `jd_input_text` mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '目标JD文本输入',
  `resume_text` mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '简历原文（180天保留）',
  `resume_text_expires_at` datetime NOT NULL COMMENT '简历原文过期时间',
  `is_resume_cleaned` tinyint NOT NULL DEFAULT 0 COMMENT '简历是否已清理：0未清理 1已清理',
  `detected_job_type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '识别出的岗位类型',
  `request_hash` char(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '请求幂等哈希',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'PENDING' COMMENT '任务状态：PENDING/RUNNING/SUCCESS/FAILED/TIMEOUT/CANCELED',
  `current_stage` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '当前阶段：PROFILE_EXTRACT/RESUME_SCORE/REPORT_GEN',
  `progress_percent` tinyint NOT NULL DEFAULT 0 COMMENT '进度百分比',
  `ai_provider` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'AI供应商标识',
  `ai_model` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'AI模型名称',
  `retry_count` tinyint NOT NULL DEFAULT 0 COMMENT '重试次数',
  `error_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '错误码',
  `error_message` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '错误信息',
  `submitted_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
  `started_at` datetime NULL DEFAULT NULL COMMENT '开始执行时间',
  `finished_at` datetime NULL DEFAULT NULL COMMENT '结束时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_diag_task_no`(`task_no` ASC) USING BTREE,
  UNIQUE INDEX `uk_diag_request_hash`(`user_id` ASC, `request_hash` ASC) USING BTREE,
  INDEX `idx_diag_user_status`(`user_id` ASC, `status` ASC, `created_at` ASC) USING BTREE,
  INDEX `idx_diag_resume_expire`(`resume_text_expires_at` ASC) USING BTREE,
  INDEX `idx_diag_target_job`(`target_job_id` ASC) USING BTREE,
  INDEX `idx_diag_resume_cleanup`(`is_resume_cleaned` ASC, `resume_text_expires_at` ASC) USING BTREE,
  CONSTRAINT `fk_diag_task_job_id` FOREIGN KEY (`target_job_id`) REFERENCES `t_job` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_diag_task_user_id` FOREIGN KEY (`user_id`) REFERENCES `t_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'AI诊断任务表（岗位画像提取+简历诊断统一流程）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of t_diagnosis_task
-- ----------------------------
INSERT INTO `t_diagnosis_task` VALUES (1, 'DG20260408000001', 3, NULL, '????Java?Spring Boot?MySQL?Redis,????????,?????????????', '3?Java??????,?????????????,??Spring Boot?MySQL?Redis?????,??????????????', '2026-10-05 11:49:20', 0, 'Java后端', '4c6532e8a419c78eed2a145fbcf4c83f977e936b543207d4cd4f09ab348faf3f', 'SUCCESS', 'REPORT_GEN', 100, 'SIMULATED', 'RULE_ENGINE_V1', 0, NULL, NULL, '2026-04-08 11:49:20', '2026-04-08 11:49:21', '2026-04-08 11:49:21', '2026-04-08 11:49:20', '2026-04-08 11:49:20');
INSERT INTO `t_diagnosis_task` VALUES (2, 'DG20260408000002', 3, NULL, '??????', '??????????,??Java?Spring??,??????????????,????????????', '2026-10-05 11:49:21', 0, '通用岗位', 'e10db4beb9175112363b86f5f86af89f0f0f74e0fee0de856ea1f80320f21387', 'CANCELED', 'PROFILE_EXTRACT', 0, 'SIMULATED', 'RULE_ENGINE_V1', 0, NULL, NULL, '2026-04-08 11:49:21', NULL, '2026-04-08 11:49:21', '2026-04-08 11:49:21', '2026-04-08 11:49:21');
INSERT INTO `t_diagnosis_task` VALUES (4, 'DG20260408650122', 7, NULL, '????Java?Spring Boot?MySQL?Redis,????????,?????????????', '3?Java??????,?????????????,??Spring Boot?MySQL?Redis?????,??????????????', '2026-10-05 11:55:50', 0, 'Java后端', 'a511be1ba7bed5c32276d9982f4cee7bbd1038fd700a6e79122dbe08f876734e', 'SUCCESS', 'REPORT_GEN', 100, 'SIMULATED', 'RULE_ENGINE_V1', 0, NULL, NULL, '2026-04-08 11:55:50', '2026-04-08 11:55:50', '2026-04-08 11:55:51', '2026-04-08 11:55:50', '2026-04-08 11:55:50');
INSERT INTO `t_diagnosis_task` VALUES (5, 'DG20260408650123', 7, NULL, '??????', '??????????,??Java?Spring??,??????????????,????????????', '2026-10-05 11:55:51', 0, '通用岗位', 'dcba67e810adad7a1d248fe7ae2a3f1b66fa3b5291d9df56bee935dcdfa6d221', 'CANCELED', 'PROFILE_EXTRACT', 0, 'SIMULATED', 'RULE_ENGINE_V1', 0, NULL, NULL, '2026-04-08 11:55:51', NULL, '2026-04-08 11:55:51', '2026-04-08 11:55:50', '2026-04-08 11:55:50');

-- ----------------------------
-- Table structure for t_interview_feedback
-- ----------------------------
DROP TABLE IF EXISTS `t_interview_feedback`;
CREATE TABLE `t_interview_feedback`  (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '反馈ID',
  `user_id` bigint UNSIGNED NOT NULL COMMENT '用户ID',
  `report_id` bigint UNSIGNED NULL DEFAULT NULL COMMENT '关联报告ID',
  `before_invite_count` int NOT NULL DEFAULT 0 COMMENT '使用前邀约数',
  `after_invite_count` int NOT NULL DEFAULT 0 COMMENT '使用后邀约数',
  `feedback_note` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '补充说明',
  `submitted_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_feedback_user_time`(`user_id` ASC, `submitted_at` ASC) USING BTREE,
  INDEX `idx_feedback_report`(`report_id` ASC) USING BTREE,
  CONSTRAINT `fk_feedback_report_id` FOREIGN KEY (`report_id`) REFERENCES `t_diagnosis_report` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_feedback_user_id` FOREIGN KEY (`user_id`) REFERENCES `t_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户面试邀约变化反馈表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of t_interview_feedback
-- ----------------------------
INSERT INTO `t_interview_feedback` VALUES (1, 3, 1, 1, 2, '?????????', '2026-04-08 11:49:21', '2026-04-08 11:49:21', '2026-04-08 11:49:21');
INSERT INTO `t_interview_feedback` VALUES (2, 7, 2, 1, 2, '?????????', '2026-04-08 11:55:51', '2026-04-08 11:55:50', '2026-04-08 11:55:50');

-- ----------------------------
-- Table structure for t_job
-- ----------------------------
DROP TABLE IF EXISTS `t_job`;
CREATE TABLE `t_job`  (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '职位ID',
  `external_job_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '外部数据源职位ID',
  `company_id` bigint UNSIGNED NOT NULL COMMENT '关联公司ID',
  `title` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '职位名称',
  `job_type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '岗位类型（后端/前端/算法等）',
  `employment_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '雇佣类型（全职/实习）',
  `city` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '城市',
  `district` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '行政区',
  `experience_level` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '经验要求（0-1年/1-3年等）',
  `education_requirement` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '学历要求',
  `salary_min` int NULL DEFAULT NULL COMMENT '最低月薪（元）',
  `salary_max` int NULL DEFAULT NULL COMMENT '最高月薪（元）',
  `salary_month_count` tinyint NULL DEFAULT NULL COMMENT '薪资月数（如13薪）',
  `is_salary_negotiable` tinyint NOT NULL DEFAULT 0 COMMENT '薪资是否面议：0否 1是',
  `jd_text` mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '职位描述原文（可配置摘要展示）',
  `requirement_text` mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '岗位要求文本',
  `skill_tags_text` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '原始技能标签文本（导入字段）',
  `source_platform` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '来源平台标识',
  `source_url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '来源原文链接',
  `source_status` tinyint NOT NULL DEFAULT 1 COMMENT '岗位状态：1在招 0下架',
  `published_at` datetime NULL DEFAULT NULL COMMENT '职位发布时间',
  `fetched_at` datetime NULL DEFAULT NULL COMMENT '数据抓取/导入时间',
  `data_version` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '数据批次版本号',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_job_external`(`external_job_id` ASC, `source_platform` ASC) USING BTREE,
  INDEX `idx_job_filter`(`city` ASC, `job_type` ASC, `experience_level` ASC, `source_status` ASC) USING BTREE,
  INDEX `idx_job_salary`(`salary_min` ASC, `salary_max` ASC) USING BTREE,
  INDEX `idx_job_company`(`company_id` ASC) USING BTREE,
  INDEX `idx_job_updated`(`updated_at` ASC) USING BTREE,
  FULLTEXT INDEX `ft_job_search`(`title`, `jd_text`, `requirement_text`),
  CONSTRAINT `fk_job_company_id` FOREIGN KEY (`company_id`) REFERENCES `t_company` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 81 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '职位主表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of t_job
-- ----------------------------
INSERT INTO `t_job` VALUES (1, 'BOSS-DEV-001', 1, 'Java高级开发工程师', '后端', '全职', '杭州', '余杭区', '3-5年', '本科', 25000, 45000, 13, 0, '1. 负责电商核心交易系统的架构设计与开发\n2. 参与高并发场景下的系统优化，保障系统稳定性\n3. 主导技术方案评审，推动技术演进\n4. 指导初级工程师，提升团队技术能力', '1. 精通Java，熟悉JVM原理及调优\n2. 熟悉Spring Boot、Spring Cloud微服务架构\n3. 熟悉MySQL，具备分库分表和性能优化经验\n4. 熟悉Redis、Kafka等中间件\n5. 良好的沟通能力和团队协作精神', 'Java,Spring Boot,Spring Cloud,MySQL,Redis,Kafka,Docker', 'BOSS直聘', 'https://www.zhipin.com/job_detail/1', 1, '2026-04-10 09:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (2, 'BOSS-DEV-002', 2, 'Go后端开发工程师', '后端', '全职', '深圳', '南山区', '1-3年', '本科', 20000, 35000, 13, 0, '1. 负责即时通讯后台服务开发\n2. 参与高可用分布式系统设计\n3. 优化服务性能，提升系统吞吐量', '1. 熟练掌握Go语言，了解runtime机制\n2. 熟悉gRPC、Protobuf\n3. 熟悉Linux、Docker、Kubernetes\n4. 了解消息队列如RabbitMQ', 'Go,gRPC,Docker,Kubernetes,Linux,Microservice', 'BOSS直聘', 'https://www.zhipin.com/job_detail/2', 1, '2026-04-12 14:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (3, 'LAGOU-DEV-003', 3, '后端开发工程师（Java方向）', '后端', '全职', '北京', '海淀区', '1-3年', '本科', 22000, 38000, 12, 0, '1. 参与内容推荐平台后端服务开发\n2. 负责核心API的设计与实现\n3. 参与技术选型和架构演进', '1. 扎实的Java基础，熟悉集合、并发、IO\n2. 熟悉Spring Boot、MyBatis-Plus\n3. 熟悉MySQL、Redis\n4. 了解微服务和容器化技术', 'Java,Spring Boot,MyBatis-Plus,MySQL,Redis,Docker', '拉勾网', 'https://www.lagou.com/job/3', 1, '2026-04-08 10:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (4, 'BOSS-DEV-004', 5, '高级Java开发工程师', '后端', '全职', '深圳', '龙岗区', '3-5年', '本科', 28000, 50000, 14, 0, '1. 负责云平台核心模块开发\n2. 参与分布式存储系统设计\n3. 技术攻关和性能优化', '1. 5年以上Java开发经验\n2. 精通Spring生态，深入理解微服务\n3. 熟悉分布式系统设计，了解CAP理论\n4. 熟悉Kubernetes、Service Mesh', 'Java,Spring Boot,Spring Cloud,Redis,Kubernetes,Docker', 'BOSS直聘', 'https://www.zhipin.com/job_detail/4', 1, '2026-04-15 08:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (5, 'ZPIN-DEV-005', 4, 'Java开发工程师', '后端', '全职', '北京', '朝阳区', '1-3年', '本科', 18000, 30000, 12, 0, '1. 负责外卖平台订单系统开发\n2. 参与系统重构和性能优化\n3. 编写技术文档和单元测试', '1. 熟悉Java，了解JVM基本原理\n2. 熟悉Spring Boot、MyBatis\n3. 熟悉MySQL基本操作\n4. 有Redis使用经验优先', 'Java,Spring Boot,MyBatis,MySQL,Redis', '智联招聘', 'https://www.zhaopin.com/job/5', 1, '2026-04-18 09:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (6, 'BOSS-DEV-006', 7, '后端开发工程师', '后端', '全职', '北京', '亦庄区', '应届', '本科', 15000, 22000, 13, 0, '1. 参与物流系统后端开发\n2. 学习和掌握公司技术栈\n3. 参与Code Review和技术分享', '1. 计算机相关专业本科及以上学历\n2. Java基础扎实，了解常用设计模式\n3. 了解Spring框架\n4. 良好的学习能力和团队合作意识', 'Java,Spring,MySQL,Linux', 'BOSS直聘', 'https://www.zhipin.com/job_detail/6', 1, '2026-04-19 10:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (7, 'LAGOU-DEV-007', 8, 'Java开发工程师', '后端', '全职', '杭州', '滨江区', '1-3年', '本科', 20000, 35000, 13, 0, '1. 负责游戏平台后端服务开发\n2. 参与高并发场景下的系统设计\n3. 优化系统响应速度', '1. 2年以上Java开发经验\n2. 熟悉Spring Boot、Netty\n3. 熟悉MySQL、MongoDB\n4. 了解分布式缓存和消息队列', 'Java,Spring Boot,Netty,MySQL,MongoDB,Redis', '拉勾网', 'https://www.lagou.com/job/7', 1, '2026-04-14 11:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (8, 'BOSS-DEV-008', 6, '后端研发工程师', '后端', '全职', '北京', '海淀区', '3-5年', '硕士', 30000, 55000, 14, 0, '1. 参与搜索引擎核心模块研发\n2. 负责大规模数据处理管道设计\n3. 技术方案设计与评审', '1. 硕士及以上学历，计算机相关专业\n2. 精通Java或C++\n3. 熟悉分布式计算框架如Spark、Flink\n4. 有搜索或推荐系统经验优先', 'Java,Spark,Flink,Kafka,Docker,Kubernetes', 'BOSS直聘', 'https://www.zhipin.com/job_detail/8', 1, '2026-04-16 09:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (9, 'ZPIN-DEV-009', 11, 'Java开发工程师（金融科技）', '后端', '全职', '上海', '浦东新区', '1-3年', '本科', 22000, 38000, 13, 0, '1. 参与银行数字化转型项目开发\n2. 负责金融交易系统后端服务\n3. 保障系统安全与合规', '1. 熟悉Java，了解JVM调优\n2. 熟悉Spring Boot、MyBatis-Plus\n3. 了解金融业务优先\n4. 良好的编码习惯和安全意识', 'Java,Spring Boot,MyBatis-Plus,MySQL,Redis', '智联招聘', 'https://www.zhaopin.com/job/9', 1, '2026-04-17 14:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (10, 'BOSS-DEV-010', 15, 'Go/Java后端开发', '后端', '全职', '上海', '长宁区', '3-5年', '本科', 25000, 45000, 13, 0, '1. 负责电商平台供应链系统开发\n2. 参与微服务架构设计与实施\n3. 保障系统高可用和高性能', '1. 3年以上后端开发经验，Go或Java均可\n2. 精通微服务架构，有实际落地经验\n3. 熟悉MySQL、Redis、Kafka\n4. 有电商或供应链经验优先', 'Go,Java,Spring Boot,MySQL,Redis,Kafka,Docker', 'BOSS直聘', 'https://www.zhipin.com/job_detail/10', 1, '2026-04-13 08:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (11, 'BOSS-FE-001', 3, '前端开发工程师', '前端', '全职', '北京', '海淀区', '1-3年', '本科', 18000, 32000, 13, 0, '1. 负责抖音创作者平台前端开发\n2. 参与前端架构设计和技术选型\n3. 优化前端性能，提升用户体验', '1. 熟练掌握Vue3或React，了解其核心原理\n2. 熟悉TypeScript、ES6+\n3. 熟悉前端工程化工具（Vite/Webpack）\n4. 有移动端H5开发经验优先', 'Vue3,TypeScript,Vite,React,HTML5,CSS3', 'BOSS直聘', 'https://www.zhipin.com/job_detail/11', 1, '2026-04-11 09:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (12, 'BOSS-FE-002', 2, '高级前端开发工程师', '前端', '全职', '深圳', '南山区', '3-5年', '本科', 25000, 45000, 13, 0, '1. 负责微信小程序框架核心能力开发\n2. 参与前端基础设施建设\n3. 推动前端技术演进和最佳实践', '1. 5年以上前端开发经验\n2. 精通React或Vue，有框架源码级理解\n3. 熟悉Node.js、构建工具链\n4. 有跨端开发经验优先', 'React,Vue3,TypeScript,Node.js,Webpack', 'BOSS直聘', 'https://www.zhipin.com/job_detail/12', 1, '2026-04-09 10:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (13, 'LAGOU-FE-003', 1, '前端开发工程师', '前端', '全职', '杭州', '余杭区', '1-3年', '本科', 20000, 35000, 13, 0, '1. 参与淘宝商家后台系统开发\n2. 负责数据可视化大屏开发\n3. 推动组件库建设和复用', '1. 熟悉Vue3、Element Plus\n2. 熟悉ECharts等可视化库\n3. 了解前端性能优化\n4. 良好的代码规范意识', 'Vue3,Element Plus,ECharts,TypeScript,Node.js', '拉勾网', 'https://www.lagou.com/job/13', 1, '2026-04-07 14:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (14, 'BOSS-FE-004', 4, '前端开发工程师', '前端', '全职', '北京', '朝阳区', '应届', '本科', 14000, 20000, 12, 0, '1. 参与美团外卖商家端前端开发\n2. 学习公司技术栈和业务\n3. 参与前端组件库维护', '1. 计算机相关专业本科及以上学历\n2. 熟悉HTML5、CSS3、JavaScript\n3. 了解Vue或React框架\n4. 对前端技术有热情', 'Vue3,JavaScript,HTML5,CSS3,Node.js', 'BOSS直聘', 'https://www.zhipin.com/job_detail/14', 1, '2026-04-20 09:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (15, 'ZPIN-FE-005', 8, '前端开发工程师', '前端', '全职', '杭州', '滨江区', '1-3年', '本科', 18000, 30000, 13, 0, '1. 负责网易云音乐Web端开发\n2. 参与音频播放器组件开发\n3. 优化页面加载性能', '1. 2年以上前端开发经验\n2. 熟练掌握React和TypeScript\n3. 熟悉音频/视频Web API优先\n4. 有跨端开发经验加分', 'React,TypeScript,HTML5,Webpack,Node.js', '智联招聘', 'https://www.zhaopin.com/job/15', 1, '2026-04-16 11:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (16, 'BOSS-FE-006', 14, '前端开发工程师', '前端', '全职', '上海', '杨浦区', '1-3年', '本科', 18000, 32000, 12, 0, '1. 参与B站创作者中心前端开发\n2. 负责视频编辑器Web端功能\n3. 优化前端体验和性能', '1. 熟练掌握Vue3和TypeScript\n2. 熟悉Canvas、WebGL优先\n3. 了解视频编解码技术加分\n4. 良好的沟通协作能力', 'Vue3,TypeScript,Canvas,WebGL,Vite', 'BOSS直聘', 'https://www.zhipin.com/job_detail/16', 1, '2026-04-18 08:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (17, 'LAGOU-FE-007', 7, '高级前端开发工程师', '前端', '全职', '北京', '亦庄区', '3-5年', '本科', 28000, 48000, 13, 0, '1. 负责京东商城核心页面开发\n2. 推动前端工程化和自动化测试\n3. 参与跨端方案设计', '1. 5年以上前端开发经验\n2. 精通React，有SSR经验\n3. 熟悉前端工程化、自动化测试\n4. 有跨端（Taro/RN）经验优先', 'React,Next.js,TypeScript,Node.js,Docker', '拉勾网', 'https://www.lagou.com/job/17', 1, '2026-04-13 14:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (18, 'BOSS-FE-008', 5, '前端开发工程师', '前端', '全职', '深圳', '龙岗区', '1-3年', '本科', 20000, 35000, 14, 0, '1. 负责华为云控制台前端开发\n2. 参与低代码平台开发\n3. 优化企业级应用体验', '1. 熟悉Vue3或React\n2. 熟悉TypeScript\n3. 了解微前端架构\n4. 有B端产品开发经验优先', 'Vue3,TypeScript,Micro Frontend,Vite,Node.js', 'BOSS直聘', 'https://www.zhipin.com/job_detail/18', 1, '2026-04-15 10:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (19, 'ZPIN-FE-009', 16, '前端开发工程师', '前端', '全职', '上海', '长宁区', '1-3年', '本科', 18000, 30000, 12, 0, '1. 参与携程旅行App H5页面开发\n2. 负责地图组件和交互优化\n3. 保障多端适配和性能', '1. 熟悉Vue3和移动端开发\n2. 了解Hybrid App开发模式\n3. 有地图SDK使用经验优先\n4. 注重用户体验', 'Vue3,JavaScript,HTML5,CSS3,Node.js', '智联招聘', 'https://www.zhaopin.com/job/19', 1, '2026-04-17 10:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (20, 'BOSS-FE-010', 12, '前端开发工程师', '前端', '全职', '北京', '海淀区', '应届', '本科', 15000, 22000, 12, 0, '1. 参与小米商城前端开发\n2. 学习前端工程化实践\n3. 参与组件库建设', '1. 计算机相关专业\n2. 熟悉HTML/CSS/JavaScript\n3. 了解Vue或React\n4. 有个人项目或开源贡献加分', 'Vue3,JavaScript,HTML5,CSS3,Vite', 'BOSS直聘', 'https://www.zhipin.com/job_detail/20', 1, '2026-04-19 14:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (21, 'BOSS-AI-001', 10, '计算机视觉算法工程师', '算法', '全职', '上海', '徐汇区', '1-3年', '硕士', 28000, 50000, 13, 0, '1. 负责人脸识别、目标检测算法研发\n2. 优化模型推理性能\n3. 跟踪前沿技术并落地应用', '1. 硕士及以上学历，CV方向\n2. 熟悉PyTorch/TensorFlow\n3. 有目标检测、图像分割等项目经验\n4. 熟悉模型优化和部署', 'Python,PyTorch,TensorFlow,CUDA,Docker', 'BOSS直聘', 'https://www.zhipin.com/job_detail/21', 1, '2026-04-10 09:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (22, 'BOSS-AI-002', 6, 'NLP算法工程师', '算法', '全职', '北京', '海淀区', '1-3年', '硕士', 30000, 55000, 14, 0, '1. 负责大语言模型训练和优化\n2. 参与搜索和推荐系统算法研发\n3. 推动AI技术产品化', '1. 硕士及以上学历，NLP方向\n2. 精通Transformer架构和预训练模型\n3. 熟悉分布式训练框架\n4. 有大模型训练经验优先', 'Python,PyTorch,Transformer,Kubernetes,Docker', 'BOSS直聘', 'https://www.zhipin.com/job_detail/22', 1, '2026-04-12 10:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (23, 'LAGOU-AI-003', 3, '推荐算法工程师', '算法', '全职', '北京', '海淀区', '3-5年', '硕士', 35000, 65000, 14, 0, '1. 负责内容推荐系统算法研发\n2. 优化推荐模型效果和性能\n3. 设计A/B测试方案', '1. 3年以上推荐系统经验\n2. 熟悉深度学习推荐模型\n3. 精通特征工程和模型评估\n4. 有大规模推荐系统经验', 'Python,TensorFlow,Spark,Hadoop,Kafka', '拉勾网', 'https://www.lagou.com/job/23', 1, '2026-04-08 09:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (24, 'BOSS-AI-004', 20, '机器学习工程师', '算法', '全职', '北京', '海淀区', '1-3年', '硕士', 25000, 45000, 13, 0, '1. 参与AutoML平台核心算法研发\n2. 开发企业级AI决策系统\n3. 优化模型训练效率', '1. 硕士及以上学历，ML方向\n2. 熟悉sklearn、XGBoost等\n3. 有AutoML研究经验优先\n4. 熟悉MLOps流程', 'Python,Scikit-learn,XGBoost,Docker,Kubernetes', 'BOSS直聘', 'https://www.zhipin.com/job_detail/24', 1, '2026-04-14 09:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (25, 'ZPIN-AI-005', 18, '机器人算法工程师', '算法', '全职', '深圳', '南山区', '3-5年', '硕士', 30000, 55000, 13, 0, '1. 负责人形机器人运动控制算法\n2. 参与SLAM和路径规划算法开发\n3. 算法仿真与实机验证', '1. 硕士及以上学历，机器人方向\n2. 熟悉ROS、SLAM\n3. 有强化学习项目经验\n4. 良好的C++编程能力', 'Python,C++,ROS,PyTorch,Linux', '智联招聘', 'https://www.zhaopin.com/job/25', 1, '2026-04-16 10:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (26, 'BOSS-AI-006', 9, '自动驾驶感知算法工程师', '算法', '全职', '深圳', '南山区', '1-3年', '硕士', 30000, 55000, 14, 0, '1. 负责无人机视觉感知算法\n2. 开发多传感器融合方案\n3. 算法在嵌入式平台的部署优化', '1. 硕士及以上学历\n2. 精通3D视觉和点云处理\n3. 熟悉TensorRT部署优化\n4. 有嵌入式AI经验优先', 'Python,C++,PyTorch,CUDA,TensorRT', 'BOSS直聘', 'https://www.zhipin.com/job_detail/26', 1, '2026-04-11 10:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (27, 'LAGOU-AI-007', 5, 'AI框架开发工程师', '算法', '全职', '深圳', '龙岗区', '3-5年', '硕士', 35000, 60000, 14, 0, '1. 参与昇腾AI计算框架开发\n2. 优化算子性能\n3. 支撑大模型训练和推理', '1. 硕士及以上学历\n2. 精通C++和CUDA编程\n3. 熟悉深度学习框架底层实现\n4. 有算子优化经验', 'C++,CUDA,Python,PyTorch,Docker', '拉勾网', 'https://www.lagou.com/job/27', 1, '2026-04-13 09:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (28, 'BOSS-AI-008', 19, '智能驾驶算法工程师', '算法', '全职', '广州', '天河区', '1-3年', '硕士', 28000, 50000, 13, 0, '1. 负责智能驾驶决策规划算法\n2. 参与端到端自动驾驶方案研发\n3. 算法仿真验证和优化', '1. 硕士及以上学历\n2. 熟悉强化学习和模仿学习\n3. 有自动驾驶相关项目经验\n4. 熟悉CARLA等仿真平台', 'Python,PyTorch,C++,ROS,Linux', 'BOSS直聘', 'https://www.zhipin.com/job_detail/28', 1, '2026-04-17 08:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (29, 'ZPIN-AI-009', 13, 'AI算法工程师', '算法', '全职', '深圳', '南山区', '应届', '硕士', 22000, 35000, 13, 0, '1. 参与手机AI影像算法研发\n2. 学习和掌握公司AI技术栈\n3. 协助模型优化和部署', '1. 硕士学历，AI相关专业\n2. 熟悉深度学习基础\n3. 有计算机视觉项目经验\n4. 良好的论文阅读能力', 'Python,PyTorch,TensorFlow,CUDA', '智联招聘', 'https://www.zhaopin.com/job/29', 1, '2026-04-19 09:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (30, 'BOSS-AI-010', 2, '语音算法工程师', '算法', '全职', '深圳', '南山区', '1-3年', '硕士', 28000, 48000, 13, 0, '1. 负责语音识别和语音合成算法\n2. 优化语音交互体验\n3. 参与多模态融合算法研发', '1. 硕士及以上学历，语音方向\n2. 熟悉Kaldi、ESPnet等\n3. 有端到端语音模型训练经验\n4. 熟悉模型量化部署', 'Python,PyTorch,Kaldi,CUDA,Docker', 'BOSS直聘', 'https://www.zhipin.com/job_detail/30', 1, '2026-04-15 14:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (31, 'BOSS-DATA-001', 4, '数据分析师', '数据', '全职', '北京', '朝阳区', '1-3年', '本科', 18000, 30000, 13, 0, '1. 负责外卖业务数据分析和洞察\n2. 构建业务指标体系\n3. 制作数据报表和可视化大屏', '1. 本科及以上学历\n2. 精通SQL，熟悉Python数据分析\n3. 熟悉Tableau或Power BI\n4. 有互联网数据分析经验优先', 'SQL,Python,Tableau,Hive,Excel', 'BOSS直聘', 'https://www.zhipin.com/job_detail/31', 1, '2026-04-09 09:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (32, 'BOSS-DATA-002', 1, '数据开发工程师', '数据', '全职', '杭州', '余杭区', '3-5年', '本科', 25000, 45000, 13, 0, '1. 负责数据仓库建设和ETL开发\n2. 优化数据处理流程和性能\n3. 保障数据质量', '1. 精通Hive、Spark\n2. 熟悉数据仓库建模方法\n3. 了解实时计算如Flink\n4. 有大数据平台运维经验', 'Hive,Spark,Flink,Hadoop,Python', 'BOSS直聘', 'https://www.zhipin.com/job_detail/32', 1, '2026-04-11 10:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (33, 'LAGOU-DATA-003', 3, '数据分析师', '数据', '全职', '北京', '海淀区', '1-3年', '本科', 20000, 35000, 13, 0, '1. 负责内容平台用户行为分析\n2. A/B测试设计与效果评估\n3. 为产品决策提供数据支持', '1. 熟练掌握SQL和Python\n2. 了解统计学基础\n3. 熟悉A/B测试方法\n4. 良好的数据敏感度', 'SQL,Python,A/B Testing,Hive,Excel', '拉勾网', 'https://www.lagou.com/job/33', 1, '2026-04-07 10:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (34, 'BOSS-DATA-004', 7, '大数据开发工程师', '数据', '全职', '北京', '亦庄区', '3-5年', '本科', 25000, 42000, 13, 0, '1. 负责京东大数据平台开发\n2. 参与实时数据管道建设\n3. 优化离线和实时计算性能', '1. 精通Java或Scala\n2. 精通Spark、Flink\n3. 熟悉Kafka、HBase\n4. 有数据湖经验优先', 'Java,Spark,Flink,Kafka,HBase', 'BOSS直聘', 'https://www.zhipin.com/job_detail/34', 1, '2026-04-13 09:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (35, 'ZPIN-DATA-005', 15, '数据分析师', '数据', '全职', '上海', '长宁区', '应届', '本科', 12000, 18000, 12, 0, '1. 参与电商数据分析工作\n2. 学习数据指标体系\n3. 制作日常数据报表', '1. 本科及以上学历，统计/数学/计算机\n2. 熟悉SQL和Excel\n3. 了解Python或R\n4. 对数据分析有热情', 'SQL,Python,Excel,Hive', '智联招聘', 'https://www.zhaopin.com/job/35', 1, '2026-04-18 09:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (36, 'BOSS-DATA-006', 16, '数据仓库工程师', '数据', '全职', '上海', '长宁区', '1-3年', '本科', 20000, 35000, 12, 0, '1. 负责旅行业务数仓建设\n2. 设计ETL流程和数据模型\n3. 保障数据准确性和时效性', '1. 熟悉数据仓库建模\n2. 精通Hive SQL\n3. 了解Airflow等调度工具\n4. 有数仓0-1建设经验优先', 'Hive,Spark,Airflow,SQL,Python', 'BOSS直聘', 'https://www.zhipin.com/job_detail/36', 1, '2026-04-16 14:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (37, 'LAGOU-DATA-007', 11, '数据开发工程师', '数据', '全职', '上海', '浦东新区', '1-3年', '本科', 22000, 38000, 13, 0, '1. 参与金融数据平台开发\n2. 负责风控数据管道建设\n3. 保障数据安全和合规', '1. 熟悉Hadoop生态\n2. 精通Spark和Hive\n3. 了解金融业务优先\n4. 有数据安全经验加分', 'Spark,Hive,Hadoop,Python,SQL', '拉勾网', 'https://www.lagou.com/job/37', 1, '2026-04-14 09:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (38, 'BOSS-DATA-008', 6, '高级数据分析师', '数据', '全职', '北京', '海淀区', '3-5年', '本科', 25000, 40000, 14, 0, '1. 负责搜索业务数据分析\n2. 搭建业务监控体系\n3. 深入分析用户搜索行为', '1. 5年以上数据分析经验\n2. 精通SQL、Python\n3. 有搜索或推荐业务经验\n4. 熟悉A/B测试和因果推断', 'SQL,Python,A/B Testing,Tableau,Hive', 'BOSS直聘', 'https://www.zhipin.com/job_detail/38', 1, '2026-04-15 11:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (39, 'ZPIN-DATA-009', 12, '数据分析师', '数据', '全职', '北京', '海淀区', '1-3年', '本科', 15000, 25000, 12, 0, '1. 负责IoT设备数据分析\n2. 构建设备质量监控体系\n3. 数据驱动产品优化', '1. 熟悉SQL和Python\n2. 了解统计学基础\n3. 有IoT数据分析经验优先\n4. 良好的沟通能力', 'SQL,Python,Hive,Excel,Tableau', '智联招聘', 'https://www.zhaopin.com/job/39', 1, '2026-04-17 10:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (40, 'BOSS-DATA-010', 8, '数据工程师', '数据', '全职', '杭州', '滨江区', '1-3年', '本科', 20000, 35000, 13, 0, '1. 负责游戏数据管道开发\n2. 参与实时数据分析系统建设\n3. 优化数据处理性能', '1. 熟悉Flink实时计算\n2. 精通Kafka和Hive\n3. 了解ClickHouse\n4. 有游戏行业数据分析经验优先', 'Flink,Kafka,Hive,ClickHouse,Python', 'BOSS直聘', 'https://www.zhipin.com/job_detail/40', 1, '2026-04-19 09:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (41, 'BOSS-OPS-001', 1, '运维开发工程师', '运维', '全职', '杭州', '余杭区', '3-5年', '本科', 22000, 40000, 13, 0, '1. 负责云原生基础设施运维\n2. 开发运维自动化平台\n3. 保障系统高可用', '1. 精通Kubernetes和Docker\n2. 熟悉Terraform、Ansible\n3. 了解Prometheus、Grafana\n4. 有SRE经验优先', 'Kubernetes,Docker,Terraform,Prometheus,Linux', 'BOSS直聘', 'https://www.zhipin.com/job_detail/41', 1, '2026-04-10 10:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (42, 'BOSS-OPS-002', 2, 'DevOps工程师', '运维', '全职', '深圳', '南山区', '1-3年', '本科', 18000, 32000, 13, 0, '1. 负责CI/CD流水线建设和维护\n2. 容器化部署和运维\n3. 监控告警体系建设', '1. 熟悉Jenkins、GitLab CI\n2. 熟悉Kubernetes和Docker\n3. 了解云服务AWS/阿里云\n4. 有自动化运维经验', 'Docker,Kubernetes,Jenkins,Linux,AWS', 'BOSS直聘', 'https://www.zhipin.com/job_detail/42', 1, '2026-04-12 09:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (43, 'LAGOU-OPS-003', 3, 'SRE工程师', '运维', '全职', '北京', '海淀区', '3-5年', '本科', 25000, 45000, 14, 0, '1. 保障核心服务稳定性\n2. 建设可观测性体系\n3. 推动混沌工程实践', '1. 3年以上SRE经验\n2. 精通Linux和网络\n3. 熟悉Prometheus全链路监控\n4. 有大规模系统稳定性经验', 'Kubernetes,Docker,Prometheus,Linux,Go', '拉勾网', 'https://www.lagou.com/job/43', 1, '2026-04-08 11:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (44, 'BOSS-OPS-004', 5, '云计算运维工程师', '运维', '全职', '深圳', '龙岗区', '1-3年', '本科', 20000, 35000, 14, 0, '1. 负责华为云平台运维\n2. 虚拟化集群管理\n3. 网络和安全运维', '1. 熟悉OpenStack或KVM\n2. 了解网络和安全基础\n3. 熟悉Shell/Python脚本\n4. 有云平台运维经验优先', 'Linux,OpenStack,Docker,Python,Shell', 'BOSS直聘', 'https://www.zhipin.com/job_detail/44', 1, '2026-04-14 09:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (45, 'ZPIN-OPS-005', 7, '运维工程师', '运维', '全职', '北京', '亦庄区', '应届', '本科', 12000, 18000, 12, 0, '1. 参与服务器运维工作\n2. 学习自动化运维工具\n3. 处理日常故障和工单', '1. 计算机相关专业\n2. 熟悉Linux基本操作\n3. 了解Shell脚本\n4. 有学习意愿和责任心', 'Linux,Shell,Docker,Python', '智联招聘', 'https://www.zhaopin.com/job/45', 1, '2026-04-18 10:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (46, 'BOSS-OPS-006', 4, '运维开发工程师', '运维', '全职', '北京', '朝阳区', '1-3年', '本科', 18000, 30000, 13, 0, '1. 负责运维平台开发\n2. 自动化运维脚本编写\n3. 监控告警和故障处理', '1. 熟悉Python/Go开发\n2. 熟悉Docker和Kubernetes\n3. 了解监控工具Zabbix/Prometheus\n4. 有运维开发经验优先', 'Python,Docker,Kubernetes,Linux,Prometheus', 'BOSS直聘', 'https://www.zhipin.com/job_detail/46', 1, '2026-04-16 09:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (47, 'LAGOU-OPS-007', 6, 'DBA数据库工程师', '运维', '全职', '北京', '海淀区', '3-5年', '本科', 25000, 42000, 13, 0, '1. 负责MySQL和Redis运维\n2. 数据库性能优化和故障处理\n3. 数据备份和高可用保障', '1. 精通MySQL原理和调优\n2. 熟悉Redis集群管理\n3. 了解分布式数据库\n4. 有大规模数据库运维经验', 'MySQL,Redis,Linux,Python,Docker', '拉勾网', 'https://www.lagou.com/job/47', 1, '2026-04-13 11:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (48, 'BOSS-OPS-008', 15, 'DevOps工程师', '运维', '全职', '上海', '长宁区', '1-3年', '本科', 20000, 35000, 13, 0, '1. 负责CI/CD流水线优化\n2. 容器化改造和K8s运维\n3. 成本优化和资源管理', '1. 熟悉Jenkins和GitLab CI\n2. 熟悉Kubernetes和Helm\n3. 了解云原生生态\n4. 有成本优化经验优先', 'Docker,Kubernetes,Jenkins,GitLab,Linux', 'BOSS直聘', 'https://www.zhipin.com/job_detail/48', 1, '2026-04-17 10:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (49, 'ZPIN-OPS-009', 16, '运维工程师', '运维', '全职', '上海', '长宁区', '1-3年', '本科', 15000, 25000, 12, 0, '1. 负责旅行平台服务器运维\n2. 监控告警处理\n3. 日常运维自动化', '1. 熟悉Linux运维\n2. 了解Nginx、MySQL\n3. 会写Shell/Python脚本\n4. 有云服务使用经验', 'Linux,Nginx,MySQL,Docker,Python', '智联招聘', 'https://www.zhaopin.com/job/49', 1, '2026-04-19 10:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (50, 'BOSS-OPS-010', 8, 'SRE工程师', '运维', '全职', '杭州', '滨江区', '3-5年', '本科', 25000, 40000, 13, 0, '1. 保障游戏服务稳定性\n2. 构建全链路可观测性\n3. 推动自动化运维', '1. 精通Linux和容器技术\n2. 熟悉Prometheus生态\n3. 有大规模服务治理经验\n4. 了解混沌工程', 'Kubernetes,Docker,Prometheus,Linux,Go', 'BOSS直聘', 'https://www.zhipin.com/job_detail/50', 1, '2026-04-15 09:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (51, 'BOSS-TEST-001', 4, '测试开发工程师', '测试', '全职', '北京', '朝阳区', '1-3年', '本科', 18000, 30000, 13, 0, '1. 负责自动化测试框架开发\n2. 编写和维护自动化测试用例\n3. 持续集成测试', '1. 熟悉Java或Python\n2. 熟悉Selenium/Appium\n3. 了解Jenkins和CI/CD\n4. 有接口测试经验优先', 'Java,Python,Selenium,Jenkins,MySQL', 'BOSS直聘', 'https://www.zhipin.com/job_detail/51', 1, '2026-04-10 09:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (52, 'BOSS-TEST-002', 3, '高级测试工程师', '测试', '全职', '北京', '海淀区', '3-5年', '本科', 22000, 38000, 13, 0, '1. 负责短视频产品测试\n2. 搭建测试基础设施\n3. 性能测试和安全测试', '1. 5年以上测试经验\n2. 精通自动化测试框架\n3. 熟悉性能测试工具JMeter\n4. 有安全测试经验优先', 'Python,Selenium,JMeter,Docker,Linux', 'BOSS直聘', 'https://www.zhipin.com/job_detail/52', 1, '2026-04-12 10:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (53, 'LAGOU-TEST-003', 1, '测试工程师', '测试', '全职', '杭州', '余杭区', '1-3年', '本科', 15000, 25000, 13, 0, '1. 参与电商系统功能测试\n2. 编写测试用例和测试报告\n3. 缺陷跟踪和管理', '1. 2年以上软件测试经验\n2. 熟悉测试理论和方法\n3. 会使用Jira管理工具\n4. 有电商测试经验优先', 'Selenium,Jira,SQL,Linux,Python', '拉勾网', 'https://www.lagou.com/job/53', 1, '2026-04-08 09:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (54, 'BOSS-TEST-004', 7, '测试开发工程师', '测试', '全职', '北京', '亦庄区', '1-3年', '本科', 20000, 35000, 13, 0, '1. 负责京东物流系统测试\n2. 开发测试工具和平台\n3. 推动测试自动化', '1. 熟悉Java或Python\n2. 熟悉接口和UI自动化\n3. 了解容器化测试环境\n4. 有物流系统测试经验优先', 'Java,Python,Selenium,Docker,MySQL', 'BOSS直聘', 'https://www.zhipin.com/job_detail/54', 1, '2026-04-14 09:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (55, 'ZPIN-TEST-005', 14, '测试工程师', '测试', '全职', '上海', '杨浦区', '应届', '本科', 10000, 15000, 12, 0, '1. 参与B站产品功能测试\n2. 学习测试方法和工具\n3. 协助编写测试用例', '1. 计算机相关专业本科\n2. 了解软件测试基础\n3. 有编程基础优先\n4. 对视频产品感兴趣', 'Python,SQL,Jira,Linux', '智联招聘', 'https://www.zhaopin.com/job/55', 1, '2026-04-18 10:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (56, 'BOSS-TEST-006', 2, '性能测试工程师', '测试', '全职', '深圳', '南山区', '3-5年', '本科', 22000, 38000, 13, 0, '1. 负责微信产品性能测试\n2. 性能瓶颈分析和优化建议\n3. 搭建性能测试平台', '1. 精通JMeter和LoadRunner\n2. 熟悉性能监控工具\n3. 了解分布式系统性能\n4. 有压测平台开发经验', 'JMeter,Python,Linux,Docker,MySQL', 'BOSS直聘', 'https://www.zhipin.com/job_detail/56', 1, '2026-04-16 09:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (57, 'LAGOU-TEST-007', 6, '测试开发工程师', '测试', '全职', '北京', '海淀区', '1-3年', '本科', 20000, 35000, 14, 0, '1. 参与搜索产品测试开发\n2. 自动化测试框架维护\n3. 测试数据管理', '1. 熟悉Python和Shell\n2. 熟悉pytest框架\n3. 了解Elasticsearch\n4. 有搜索测试经验优先', 'Python,pytest,Selenium,Docker,Linux', '拉勾网', 'https://www.lagou.com/job/57', 1, '2026-04-13 09:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (58, 'BOSS-TEST-008', 5, '安全测试工程师', '测试', '全职', '深圳', '龙岗区', '1-3年', '本科', 22000, 40000, 14, 0, '1. 负责产品安全测试和渗透测试\n2. 安全漏洞挖掘和修复验证\n3. 安全规范建设', '1. 熟悉Web安全测试方法\n2. 熟悉Burp Suite等工具\n3. 了解OWASP Top 10\n4. 有渗透测试经验优先', 'Python,Linux,Burp Suite,SQL,Docker', 'BOSS直聘', 'https://www.zhipin.com/job_detail/58', 1, '2026-04-17 10:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (59, 'ZPIN-TEST-009', 15, '软件测试工程师', '测试', '全职', '上海', '长宁区', '1-3年', '本科', 14000, 22000, 12, 0, '1. 负责电商平台功能测试\n2. 接口测试和回归测试\n3. 测试文档编写', '1. 2年以上测试经验\n2. 熟悉接口测试工具\n3. 会基本的SQL查询\n4. 有电商测试经验优先', 'SQL,Selenium,Jira,Python,Linux', '智联招聘', 'https://www.zhaopin.com/job/59', 1, '2026-04-19 10:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (60, 'BOSS-TEST-010', 8, '游戏测试工程师', '测试', '全职', '杭州', '滨江区', '1-3年', '本科', 12000, 20000, 12, 0, '1. 负责游戏功能测试\n2. 游戏体验和平衡性测试\n3. 自动化测试工具开发', '1. 热爱游戏，了解游戏设计\n2. 熟悉Python自动化测试\n3. 有游戏测试经验优先\n4. 良好的沟通能力', 'Python,Selenium,SQL,Linux', 'BOSS直聘', 'https://www.zhipin.com/job_detail/60', 1, '2026-04-15 14:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (61, 'BOSS-PM-001', 3, '产品经理', '产品', '全职', '北京', '海淀区', '1-3年', '本科', 18000, 30000, 13, 0, '1. 负责内容创作者工具产品规划\n2. 竞品分析和用户调研\n3. 需求文档编写和项目推进', '1. 2年以上互联网产品经验\n2. 熟悉Axure/Figma等原型工具\n3. 良好的数据分析能力\n4. 有内容或社交产品经验优先', 'Axure,Figma,SQL,数据分析,用户调研', 'BOSS直聘', 'https://www.zhipin.com/job_detail/61', 1, '2026-04-10 09:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (62, 'BOSS-PM-002', 4, '高级产品经理', '产品', '全职', '北京', '朝阳区', '3-5年', '本科', 25000, 45000, 13, 0, '1. 负责外卖商家端产品策略\n2. 搭建商家经营分析体系\n3. 推动产品创新和增长', '1. 5年以上产品经验\n2. 有B端产品0-1经验\n3. 数据驱动决策能力强\n4. 有本地生活行业经验', 'Axure,SQL,数据分析,项目管理', 'BOSS直聘', 'https://www.zhipin.com/job_detail/62', 1, '2026-04-12 10:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (63, 'LAGOU-PM-003', 2, '产品经理', '产品', '全职', '深圳', '南山区', '1-3年', '本科', 20000, 35000, 13, 0, '1. 负责微信支付产品规划\n2. 支付场景创新和体验优化\n3. 跨部门协作推动落地', '1. 2年以上支付或金融产品经验\n2. 了解支付行业和监管要求\n3. 优秀的沟通和协调能力\n4. 数据驱动思维', 'Axure,SQL,数据分析,用户调研', '拉勾网', 'https://www.lagou.com/job/63', 1, '2026-04-08 10:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (64, 'BOSS-PM-004', 1, '产品经理', '产品', '全职', '杭州', '余杭区', '1-3年', '本科', 18000, 32000, 13, 0, '1. 负责阿里云产品线规划\n2. 竞品分析和技术趋势研究\n3. 客户需求挖掘和产品迭代', '1. 有云计算或SaaS产品经验\n2. 熟悉云服务产品体系\n3. 良好的技术理解力\n4. 有ToB产品经验优先', 'Axure,Figma,SQL,数据分析', 'BOSS直聘', 'https://www.zhipin.com/job_detail/64', 1, '2026-04-14 09:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (65, 'ZPIN-PM-005', 14, '产品经理', '产品', '全职', '上海', '杨浦区', '应届', '本科', 12000, 18000, 12, 0, '1. 参与B站社区产品工作\n2. 学习产品方法论\n3. 协助需求分析和文档编写', '1. 本科及以上学历\n2. 对产品经理岗位有认知\n3. 良好的逻辑思维\n4. B站深度用户优先', 'Axure,数据分析,用户调研', '智联招聘', 'https://www.zhaopin.com/job/65', 1, '2026-04-18 09:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (66, 'BOSS-PM-006', 7, '产品经理', '产品', '全职', '北京', '亦庄区', '1-3年', '本科', 18000, 30000, 13, 0, '1. 负责京东物流产品规划\n2. 供应链系统设计\n3. 数据驱动的产品优化', '1. 2年以上产品经验\n2. 有物流或供应链产品经验\n3. 熟悉B端产品设计\n4. 优秀的需求分析能力', 'Axure,SQL,数据分析,项目管理', 'BOSS直聘', 'https://www.zhipin.com/job_detail/66', 1, '2026-04-16 10:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (67, 'LAGOU-PM-007', 5, '产品经理', '产品', '全职', '深圳', '龙岗区', '3-5年', '本科', 25000, 40000, 14, 0, '1. 负责华为云开发者工具产品\n2. 开发者生态建设\n3. 产品GTM策略', '1. 5年以上产品经验\n2. 有开发者工具或平台产品经验\n3. 熟悉云计算技术\n4. 优秀的战略思维', 'Axure,Figma,SQL,数据分析,项目管理', '拉勾网', 'https://www.lagou.com/job/67', 1, '2026-04-13 11:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (68, 'BOSS-PM-008', 16, '产品经理', '产品', '全职', '上海', '长宁区', '1-3年', '本科', 15000, 25000, 12, 0, '1. 负责携程旅行产品优化\n2. 用户预订流程体验提升\n3. 竞品分析和产品迭代', '1. 2年以上产品经验\n2. 有旅行或O2O产品经验\n3. 熟悉移动端产品设计\n4. 数据驱动思维', 'Axure,SQL,数据分析,用户调研', 'BOSS直聘', 'https://www.zhipin.com/job_detail/68', 1, '2026-04-17 10:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (69, 'ZPIN-PM-009', 15, '产品经理', '产品', '全职', '上海', '长宁区', '1-3年', '本科', 18000, 30000, 12, 0, '1. 负责拼多多农产品供应链产品\n2. 产地直采流程优化\n3. 用户体验和转化提升', '1. 2年以上产品经验\n2. 有电商或供应链产品经验\n3. 了解下沉市场\n4. 数据驱动决策', 'Axure,SQL,数据分析,用户调研', '智联招聘', 'https://www.zhaopin.com/job/69', 1, '2026-04-19 10:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (70, 'BOSS-PM-010', 6, 'AI产品经理', '产品', '全职', '北京', '海淀区', '1-3年', '本科', 22000, 40000, 14, 0, '1. 负责百度AI开放平台产品\n2. 大模型API产品设计\n3. AI能力和场景的匹配', '1. 有AI产品经验\n2. 了解大模型能力和限制\n3. 熟悉API产品设计\n4. 技术理解力强', 'Axure,SQL,数据分析,AI知识', 'BOSS直聘', 'https://www.zhipin.com/job_detail/70', 1, '2026-04-15 09:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (71, 'BOSS-DES-001', 3, 'UI设计师', '设计', '全职', '北京', '海淀区', '1-3年', '本科', 15000, 25000, 13, 0, '1. 负责短视频App的UI设计\n2. 参与设计规范的建立和维护\n3. 与产品、开发协作推动设计落地', '1. 2年以上UI设计经验\n2. 精通Figma\n3. 有移动端设计经验\n4. 了解设计系统和组件化', 'Figma,Sketch,Photoshop,Illustrator', 'BOSS直聘', 'https://www.zhipin.com/job_detail/71', 1, '2026-04-10 09:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (72, 'BOSS-DES-002', 2, '交互设计师', '设计', '全职', '深圳', '南山区', '3-5年', '本科', 22000, 38000, 13, 0, '1. 负责微信核心功能的交互设计\n2. 用户研究和可用性测试\n3. 设计规范和设计语言建设', '1. 5年以上交互设计经验\n2. 精通用户研究和可用性测试\n3. 有设计系统建设经验\n4. 优秀的沟通和表达能力', 'Figma,Principle,Photoshop,用户研究', 'BOSS直聘', 'https://www.zhipin.com/job_detail/72', 1, '2026-04-12 10:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (73, 'LAGOU-DES-003', 1, '视觉设计师', '设计', '全职', '杭州', '余杭区', '1-3年', '本科', 15000, 28000, 13, 0, '1. 负责电商大促活动视觉设计\n2. 品牌视觉形象维护\n3. 营销素材设计', '1. 2年以上视觉设计经验\n2. 精通Photoshop和Illustrator\n3. 有电商设计经验优先\n4. 良好的审美和创意能力', 'Photoshop,Illustrator,Figma,C4D', '拉勾网', 'https://www.lagou.com/job/73', 1, '2026-04-08 10:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (74, 'BOSS-DES-004', 4, 'UX设计师', '设计', '全职', '北京', '朝阳区', '1-3年', '本科', 18000, 30000, 13, 0, '1. 负责外卖App用户体验设计\n2. 用户旅程地图和痛点分析\n3. 交互方案设计和验证', '1. 2年以上UX设计经验\n2. 熟悉用户研究方法\n3. 精通Figma和原型工具\n4. 有O2O产品设计经验', 'Figma,Axure,用户研究,Photoshop', 'BOSS直聘', 'https://www.zhipin.com/job_detail/74', 1, '2026-04-14 09:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (75, 'ZPIN-DES-005', 14, 'UI设计师', '设计', '全职', '上海', '杨浦区', '应届', '本科', 10000, 15000, 12, 0, '1. 参与B站移动端UI设计\n2. 学习设计规范和流程\n3. 协助设计素材整理', '1. 设计相关专业本科\n2. 熟练使用Figma\n3. 有设计作品集\n4. 对视频社区有了解', 'Figma,Sketch,Photoshop,Illustrator', '智联招聘', 'https://www.zhaopin.com/job/75', 1, '2026-04-18 10:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (76, 'BOSS-DES-006', 9, '工业设计师', '设计', '全职', '深圳', '南山区', '1-3年', '本科', 15000, 28000, 13, 0, '1. 参与无人机产品设计\n2. 产品外观和结构设计\n3. 设计方案的3D建模和渲染', '1. 工业设计专业\n2. 精通Rhino/SolidWorks\n3. 有消费电子产品设计经验\n4. 了解CMF设计', 'Rhino,SolidWorks,KeyShot,Photoshop', 'BOSS直聘', 'https://www.zhipin.com/job_detail/76', 1, '2026-04-16 09:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (77, 'LAGOU-DES-007', 7, '高级UI设计师', '设计', '全职', '北京', '亦庄区', '3-5年', '本科', 22000, 38000, 13, 0, '1. 负责京东设计系统建设\n2. 制定设计规范和组件库\n3. 推动设计一致性', '1. 5年以上UI设计经验\n2. 有设计系统0-1建设经验\n3. 精通Figma和Design Token\n4. 优秀的设计审美', 'Figma,Design Token,Sketch,Photoshop', '拉勾网', 'https://www.lagou.com/job/77', 1, '2026-04-13 09:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (78, 'BOSS-DES-008', 5, 'UI/UX设计师', '设计', '全职', '深圳', '龙岗区', '1-3年', '本科', 18000, 30000, 14, 0, '1. 负责华为云控制台设计\n2. B端产品交互和视觉设计\n3. 设计规范维护', '1. 有B端产品设计经验\n2. 精通Figma\n3. 了解企业级设计模式\n4. 有设计系统经验优先', 'Figma,Axure,Sketch,Photoshop', 'BOSS直聘', 'https://www.zhipin.com/job_detail/78', 1, '2026-04-17 10:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (79, 'ZPIN-DES-009', 12, 'UI设计师', '设计', '全职', '北京', '海淀区', '1-3年', '本科', 14000, 22000, 12, 0, '1. 负责小米IoT产品UI设计\n2. 多端适配设计\n3. 设计走查和还原度跟进', '1. 2年以上UI设计经验\n2. 熟悉多端设计规范\n3. 精通Figma和Sketch\n4. 有IoT或智能家居设计经验优先', 'Figma,Sketch,Photoshop,Illustrator', '智联招聘', 'https://www.zhaopin.com/job/79', 1, '2026-04-19 09:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_job` VALUES (80, 'BOSS-DES-010', 16, '视觉设计师', '设计', '全职', '上海', '长宁区', '1-3年', '本科', 15000, 25000, 12, 0, '1. 负责携程旅行品牌视觉设计\n2. 营销活动和专题页设计\n3. 社交媒体视觉素材', '1. 2年以上视觉设计经验\n2. 精通Photoshop和Illustrator\n3. 有品牌设计经验\n4. 了解旅行行业优先', 'Photoshop,Illustrator,Figma,C4D', 'BOSS直聘', 'https://www.zhipin.com/job_detail/80', 1, '2026-04-15 14:00:00', '2026-04-20 10:00:00', 'v2026Q2', '2026-04-24 09:53:43', '2026-04-24 09:53:43');

-- ----------------------------
-- Table structure for t_job_skill
-- ----------------------------
DROP TABLE IF EXISTS `t_job_skill`;
CREATE TABLE `t_job_skill`  (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `job_id` bigint UNSIGNED NOT NULL COMMENT '职位ID',
  `skill_id` bigint UNSIGNED NOT NULL COMMENT '技能ID',
  `importance_level` tinyint NOT NULL DEFAULT 2 COMMENT '重要级别：1必备 2重要 3加分',
  `source_type` tinyint NOT NULL DEFAULT 1 COMMENT '来源类型：1数据导入 2模型抽取',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_job_skill`(`job_id` ASC, `skill_id` ASC) USING BTREE,
  INDEX `idx_job_skill_job`(`job_id` ASC) USING BTREE,
  INDEX `idx_job_skill_skill`(`skill_id` ASC) USING BTREE,
  CONSTRAINT `fk_job_skill_job_id` FOREIGN KEY (`job_id`) REFERENCES `t_job` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_job_skill_skill_id` FOREIGN KEY (`skill_id`) REFERENCES `t_skill_tag` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 296 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '职位-技能关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of t_job_skill
-- ----------------------------
INSERT INTO `t_job_skill` VALUES (1, 1, 1, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (2, 1, 7, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (3, 1, 14, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (4, 1, 15, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (5, 2, 3, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (6, 2, 19, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (7, 2, 20, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (8, 2, 21, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (9, 3, 1, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (10, 3, 7, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (11, 3, 11, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (12, 3, 14, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (13, 4, 1, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (14, 4, 7, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (15, 4, 8, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (16, 4, 20, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (17, 5, 1, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (18, 5, 7, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (19, 5, 14, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (20, 5, 15, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (21, 6, 1, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (22, 6, 7, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (23, 6, 14, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (24, 6, 21, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (25, 7, 1, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (26, 7, 7, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (27, 7, 14, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (28, 7, 15, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (29, 8, 1, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (30, 8, 28, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (31, 8, 29, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (32, 8, 18, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (33, 9, 1, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (34, 9, 7, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (35, 9, 11, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (36, 9, 14, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (37, 10, 3, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (38, 10, 1, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (39, 10, 7, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (40, 10, 14, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (41, 11, 9, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (42, 11, 6, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (43, 11, 25, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (44, 11, 5, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (45, 12, 10, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (46, 12, 9, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (47, 12, 6, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (48, 12, 26, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (49, 13, 9, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (50, 13, 6, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (51, 13, 14, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (52, 13, 26, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (53, 14, 9, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (54, 14, 5, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (55, 14, 26, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (56, 14, 6, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (57, 15, 10, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (58, 15, 6, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (59, 15, 5, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (60, 15, 26, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (61, 16, 9, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (62, 16, 6, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (63, 16, 25, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (64, 16, 26, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (65, 17, 10, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (66, 17, 6, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (67, 17, 26, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (68, 17, 19, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (69, 18, 9, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (70, 18, 6, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (71, 18, 25, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (72, 18, 26, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (73, 19, 9, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (74, 19, 5, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (75, 19, 26, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (76, 19, 6, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (77, 20, 9, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (78, 20, 5, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (79, 20, 25, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (80, 20, 6, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (81, 21, 2, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (82, 21, 12, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (83, 21, 13, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (84, 21, 19, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (85, 22, 2, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (86, 22, 12, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (87, 22, 20, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (88, 22, 19, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (89, 23, 2, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (90, 23, 13, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (91, 23, 28, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (92, 23, 30, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (93, 24, 2, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (94, 24, 12, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (95, 24, 19, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (96, 24, 20, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (97, 25, 2, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (98, 25, 4, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (99, 25, 12, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (100, 25, 21, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (101, 26, 2, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (102, 26, 4, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (103, 26, 12, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (104, 26, 19, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (105, 27, 4, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (106, 27, 2, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (107, 27, 12, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (108, 27, 19, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (109, 28, 2, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (110, 28, 12, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (111, 28, 4, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (112, 28, 21, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (113, 29, 2, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (114, 29, 12, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (115, 29, 13, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (116, 29, 19, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (117, 30, 2, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (118, 30, 12, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (119, 30, 19, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (120, 30, 21, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (121, 31, 14, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (122, 31, 2, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (123, 31, 17, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (124, 31, 37, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (125, 32, 17, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (126, 32, 28, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (127, 32, 29, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (128, 32, 2, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (129, 33, 14, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (130, 33, 2, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (131, 33, 17, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (132, 33, 39, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (133, 34, 1, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (134, 34, 28, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (135, 34, 29, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (136, 34, 18, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (137, 35, 14, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (138, 35, 2, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (139, 35, 17, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (140, 35, 37, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (141, 36, 17, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (142, 36, 28, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (143, 36, 2, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (144, 36, 14, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (145, 37, 28, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (146, 37, 17, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (147, 37, 30, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (148, 37, 2, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (149, 38, 14, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (150, 38, 2, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (151, 38, 39, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (152, 38, 17, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (153, 39, 14, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (154, 39, 2, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (155, 39, 17, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (156, 39, 37, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (157, 40, 29, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (158, 40, 18, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (159, 40, 17, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (160, 40, 2, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (161, 41, 20, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (162, 41, 19, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (163, 41, 32, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (164, 41, 31, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (165, 42, 19, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (166, 42, 20, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (167, 42, 23, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (168, 42, 21, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (169, 43, 20, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (170, 43, 19, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (171, 43, 31, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (172, 43, 21, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (173, 44, 21, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (174, 44, 19, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (175, 44, 2, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (176, 44, 20, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (177, 45, 21, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (178, 45, 19, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (179, 45, 2, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (180, 45, 20, 3, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (181, 46, 2, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (182, 46, 19, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (183, 46, 20, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (184, 46, 31, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (185, 47, 14, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (186, 47, 15, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (187, 47, 21, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (188, 47, 19, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (189, 48, 19, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (190, 48, 20, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (191, 48, 23, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (192, 48, 21, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (193, 49, 21, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (194, 49, 14, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (195, 49, 19, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (196, 49, 2, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (197, 50, 20, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (198, 50, 19, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (199, 50, 31, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (200, 50, 21, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (201, 51, 1, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (202, 51, 2, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (203, 51, 33, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (204, 51, 23, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (205, 52, 2, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (206, 52, 33, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (207, 52, 34, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (208, 52, 19, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (209, 53, 33, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (210, 53, 14, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (211, 53, 21, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (212, 53, 2, 3, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (213, 54, 1, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (214, 54, 2, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (215, 54, 33, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (216, 54, 19, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (217, 55, 2, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (218, 55, 14, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (219, 55, 33, 3, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (220, 55, 21, 3, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (221, 56, 34, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (222, 56, 2, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (223, 56, 21, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (224, 56, 19, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (225, 57, 2, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (226, 57, 33, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (227, 57, 19, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (228, 57, 21, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (229, 58, 2, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (230, 58, 21, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (231, 58, 14, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (232, 58, 19, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (233, 59, 14, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (234, 59, 33, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (235, 59, 2, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (236, 59, 21, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (237, 60, 2, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (238, 60, 33, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (239, 60, 14, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (240, 60, 21, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (241, 61, 35, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (242, 61, 24, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (243, 61, 14, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (244, 61, 37, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (245, 62, 35, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (246, 62, 14, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (247, 62, 37, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (248, 62, 40, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (249, 63, 35, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (250, 63, 14, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (251, 63, 37, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (252, 63, 38, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (253, 64, 35, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (254, 64, 24, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (255, 64, 14, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (256, 64, 37, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (257, 65, 35, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (258, 65, 37, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (259, 65, 38, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (260, 66, 35, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (261, 66, 14, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (262, 66, 37, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (263, 66, 40, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (264, 67, 35, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (265, 67, 24, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (266, 67, 14, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (267, 67, 40, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (268, 68, 35, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (269, 68, 14, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (270, 68, 37, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (271, 68, 38, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (272, 69, 35, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (273, 69, 14, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (274, 69, 37, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (275, 69, 38, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (276, 70, 35, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (277, 70, 14, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (278, 70, 37, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (279, 70, 2, 3, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (280, 71, 24, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (281, 71, 9, 3, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (282, 71, 10, 3, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (283, 72, 24, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (284, 72, 38, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (285, 73, 24, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (286, 74, 24, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (287, 74, 35, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (288, 74, 38, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (289, 75, 24, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (290, 76, 24, 3, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (291, 77, 24, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (292, 78, 24, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (293, 78, 35, 2, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (294, 79, 24, 1, 1, '2026-04-24 09:53:43');
INSERT INTO `t_job_skill` VALUES (295, 80, 24, 2, 1, '2026-04-24 09:53:43');

-- ----------------------------
-- Table structure for t_market_snapshot
-- ----------------------------
DROP TABLE IF EXISTS `t_market_snapshot`;
CREATE TABLE `t_market_snapshot`  (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '快照ID',
  `snapshot_date` date NOT NULL COMMENT '快照日期',
  `snapshot_granularity` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '粒度：WEEK/MONTH',
  `city` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'ALL' COMMENT '城市维度',
  `job_type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'ALL' COMMENT '岗位类型维度',
  `experience_level` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'ALL' COMMENT '经验维度',
  `metric_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '指标类型：SKILL_HEAT/SALARY_DISTRIBUTION/JOB_TREND',
  `metric_key` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '指标键（如Java/avg_salary/job_count）',
  `metric_value` decimal(16, 4) NOT NULL COMMENT '指标值',
  `metric_ext` json NULL COMMENT '扩展字段（图表附加信息）',
  `data_version` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '数据批次版本号',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_market_snapshot`(`snapshot_date` ASC, `snapshot_granularity` ASC, `city` ASC, `job_type` ASC, `experience_level` ASC, `metric_type` ASC, `metric_key` ASC) USING BTREE,
  INDEX `idx_market_filter`(`city` ASC, `job_type` ASC, `experience_level` ASC, `metric_type` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 31 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '市场洞察快照表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of t_market_snapshot
-- ----------------------------
INSERT INTO `t_market_snapshot` VALUES (1, '2026-04-20', 'WEEK', 'ALL', 'ALL', 'ALL', 'SKILL_HEAT', 'Java', 95.0000, '{\"count\": 42}', 'v2026Q2', '2026-04-24 09:53:43');
INSERT INTO `t_market_snapshot` VALUES (2, '2026-04-20', 'WEEK', 'ALL', 'ALL', 'ALL', 'SKILL_HEAT', 'Python', 88.5000, '{\"count\": 38}', 'v2026Q2', '2026-04-24 09:53:43');
INSERT INTO `t_market_snapshot` VALUES (3, '2026-04-20', 'WEEK', 'ALL', 'ALL', 'ALL', 'SKILL_HEAT', 'Vue3', 75.3000, '{\"count\": 28}', 'v2026Q2', '2026-04-24 09:53:43');
INSERT INTO `t_market_snapshot` VALUES (4, '2026-04-20', 'WEEK', 'ALL', 'ALL', 'ALL', 'SKILL_HEAT', 'React', 72.1000, '{\"count\": 26}', 'v2026Q2', '2026-04-24 09:53:43');
INSERT INTO `t_market_snapshot` VALUES (5, '2026-04-20', 'WEEK', 'ALL', 'ALL', 'ALL', 'SKILL_HEAT', 'Spring Boot', 85.2000, '{\"count\": 35}', 'v2026Q2', '2026-04-24 09:53:43');
INSERT INTO `t_market_snapshot` VALUES (6, '2026-04-20', 'WEEK', 'ALL', 'ALL', 'ALL', 'SKILL_HEAT', 'MySQL', 80.0000, '{\"count\": 32}', 'v2026Q2', '2026-04-24 09:53:43');
INSERT INTO `t_market_snapshot` VALUES (7, '2026-04-20', 'WEEK', 'ALL', 'ALL', 'ALL', 'SKILL_HEAT', 'Redis', 70.5000, '{\"count\": 25}', 'v2026Q2', '2026-04-24 09:53:43');
INSERT INTO `t_market_snapshot` VALUES (8, '2026-04-20', 'WEEK', 'ALL', 'ALL', 'ALL', 'SKILL_HEAT', 'Docker', 65.8000, '{\"count\": 22}', 'v2026Q2', '2026-04-24 09:53:43');
INSERT INTO `t_market_snapshot` VALUES (9, '2026-04-20', 'WEEK', 'ALL', 'ALL', 'ALL', 'SKILL_HEAT', 'Kubernetes', 58.4000, '{\"count\": 18}', 'v2026Q2', '2026-04-24 09:53:43');
INSERT INTO `t_market_snapshot` VALUES (10, '2026-04-20', 'WEEK', 'ALL', 'ALL', 'ALL', 'SKILL_HEAT', 'TypeScript', 68.2000, '{\"count\": 24}', 'v2026Q2', '2026-04-24 09:53:43');
INSERT INTO `t_market_snapshot` VALUES (11, '2026-04-20', 'WEEK', 'ALL', 'ALL', 'ALL', 'SALARY_DISTRIBUTION', '0-10K', 5.0000, NULL, 'v2026Q2', '2026-04-24 09:53:43');
INSERT INTO `t_market_snapshot` VALUES (12, '2026-04-20', 'WEEK', 'ALL', 'ALL', 'ALL', 'SALARY_DISTRIBUTION', '10K-15K', 12.0000, NULL, 'v2026Q2', '2026-04-24 09:53:43');
INSERT INTO `t_market_snapshot` VALUES (13, '2026-04-20', 'WEEK', 'ALL', 'ALL', 'ALL', 'SALARY_DISTRIBUTION', '15K-20K', 20.0000, NULL, 'v2026Q2', '2026-04-24 09:53:43');
INSERT INTO `t_market_snapshot` VALUES (14, '2026-04-20', 'WEEK', 'ALL', 'ALL', 'ALL', 'SALARY_DISTRIBUTION', '20K-25K', 22.0000, NULL, 'v2026Q2', '2026-04-24 09:53:43');
INSERT INTO `t_market_snapshot` VALUES (15, '2026-04-20', 'WEEK', 'ALL', 'ALL', 'ALL', 'SALARY_DISTRIBUTION', '25K-30K', 18.0000, NULL, 'v2026Q2', '2026-04-24 09:53:43');
INSERT INTO `t_market_snapshot` VALUES (16, '2026-04-20', 'WEEK', 'ALL', 'ALL', 'ALL', 'SALARY_DISTRIBUTION', '30K+', 15.0000, NULL, 'v2026Q2', '2026-04-24 09:53:43');
INSERT INTO `t_market_snapshot` VALUES (17, '2026-04-20', 'MONTH', 'ALL', 'ALL', 'ALL', 'JOB_TREND', '2025-11', 58.0000, NULL, 'v2026Q2', '2026-04-24 09:53:43');
INSERT INTO `t_market_snapshot` VALUES (18, '2026-04-20', 'MONTH', 'ALL', 'ALL', 'ALL', 'JOB_TREND', '2025-12', 52.0000, NULL, 'v2026Q2', '2026-04-24 09:53:43');
INSERT INTO `t_market_snapshot` VALUES (19, '2026-04-20', 'MONTH', 'ALL', 'ALL', 'ALL', 'JOB_TREND', '2026-01', 65.0000, NULL, 'v2026Q2', '2026-04-24 09:53:43');
INSERT INTO `t_market_snapshot` VALUES (20, '2026-04-20', 'MONTH', 'ALL', 'ALL', 'ALL', 'JOB_TREND', '2026-02', 60.0000, NULL, 'v2026Q2', '2026-04-24 09:53:43');
INSERT INTO `t_market_snapshot` VALUES (21, '2026-04-20', 'MONTH', 'ALL', 'ALL', 'ALL', 'JOB_TREND', '2026-03', 72.0000, NULL, 'v2026Q2', '2026-04-24 09:53:43');
INSERT INTO `t_market_snapshot` VALUES (22, '2026-04-20', 'MONTH', 'ALL', 'ALL', 'ALL', 'JOB_TREND', '2026-04', 80.0000, NULL, 'v2026Q2', '2026-04-24 09:53:43');
INSERT INTO `t_market_snapshot` VALUES (23, '2026-04-20', 'WEEK', 'ALL', '后端', 'ALL', 'SALARY_DISTRIBUTION', '15K-20K', 8.0000, NULL, 'v2026Q2', '2026-04-24 09:53:43');
INSERT INTO `t_market_snapshot` VALUES (24, '2026-04-20', 'WEEK', 'ALL', '后端', 'ALL', 'SALARY_DISTRIBUTION', '20K-25K', 15.0000, NULL, 'v2026Q2', '2026-04-24 09:53:43');
INSERT INTO `t_market_snapshot` VALUES (25, '2026-04-20', 'WEEK', 'ALL', '后端', 'ALL', 'SALARY_DISTRIBUTION', '25K-30K', 25.0000, NULL, 'v2026Q2', '2026-04-24 09:53:43');
INSERT INTO `t_market_snapshot` VALUES (26, '2026-04-20', 'WEEK', 'ALL', '后端', 'ALL', 'SALARY_DISTRIBUTION', '30K+', 30.0000, NULL, 'v2026Q2', '2026-04-24 09:53:43');
INSERT INTO `t_market_snapshot` VALUES (27, '2026-04-20', 'WEEK', 'ALL', '前端', 'ALL', 'SALARY_DISTRIBUTION', '10K-15K', 10.0000, NULL, 'v2026Q2', '2026-04-24 09:53:43');
INSERT INTO `t_market_snapshot` VALUES (28, '2026-04-20', 'WEEK', 'ALL', '前端', 'ALL', 'SALARY_DISTRIBUTION', '15K-20K', 25.0000, NULL, 'v2026Q2', '2026-04-24 09:53:43');
INSERT INTO `t_market_snapshot` VALUES (29, '2026-04-20', 'WEEK', 'ALL', '前端', 'ALL', 'SALARY_DISTRIBUTION', '20K-25K', 30.0000, NULL, 'v2026Q2', '2026-04-24 09:53:43');
INSERT INTO `t_market_snapshot` VALUES (30, '2026-04-20', 'WEEK', 'ALL', '前端', 'ALL', 'SALARY_DISTRIBUTION', '25K-30K', 20.0000, NULL, 'v2026Q2', '2026-04-24 09:53:43');

-- ----------------------------
-- Table structure for t_metric_event
-- ----------------------------
DROP TABLE IF EXISTS `t_metric_event`;
CREATE TABLE `t_metric_event`  (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '事件ID',
  `event_type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '事件类型：DIAGNOSIS_SUBMITTED/DIAGNOSIS_COMPLETED/QUESTIONNAIRE_SUBMITTED',
  `user_id` bigint UNSIGNED NULL DEFAULT NULL COMMENT '用户ID',
  `task_id` bigint UNSIGNED NULL DEFAULT NULL COMMENT '诊断任务ID',
  `event_value` decimal(16, 4) NULL DEFAULT NULL COMMENT '事件数值（可选）',
  `event_payload` json NULL COMMENT '事件扩展信息',
  `event_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '事件时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_metric_type_time`(`event_type` ASC, `event_time` ASC) USING BTREE,
  INDEX `idx_metric_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_metric_task`(`task_id` ASC) USING BTREE,
  CONSTRAINT `fk_metric_task_id` FOREIGN KEY (`task_id`) REFERENCES `t_diagnosis_task` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_metric_user_id` FOREIGN KEY (`user_id`) REFERENCES `t_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '验收指标事件表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of t_metric_event
-- ----------------------------
INSERT INTO `t_metric_event` VALUES (1, 'DIAGNOSIS_SUBMITTED', 3, 1, NULL, '{\"taskNo\": \"DG20260408000001\"}', '2026-04-08 11:49:21', '2026-04-08 11:49:20');
INSERT INTO `t_metric_event` VALUES (2, 'DIAGNOSIS_COMPLETED', 3, 1, NULL, '{\"taskNo\": \"DG20260408000001\"}', '2026-04-08 11:49:21', '2026-04-08 11:49:20');
INSERT INTO `t_metric_event` VALUES (3, 'QUESTIONNAIRE_SUBMITTED', 3, 1, NULL, '{\"source\": \"feedback\"}', '2026-04-08 11:49:21', '2026-04-08 11:49:21');
INSERT INTO `t_metric_event` VALUES (4, 'DIAGNOSIS_SUBMITTED', 3, 2, NULL, '{\"taskNo\": \"DG20260408000002\"}', '2026-04-08 11:49:21', '2026-04-08 11:49:21');
INSERT INTO `t_metric_event` VALUES (5, 'DIAGNOSIS_SUBMITTED', 7, 4, NULL, '{\"taskNo\": \"DG20260408650122\"}', '2026-04-08 11:55:50', '2026-04-08 11:55:50');
INSERT INTO `t_metric_event` VALUES (6, 'DIAGNOSIS_COMPLETED', 7, 4, NULL, '{\"taskNo\": \"DG20260408650122\"}', '2026-04-08 11:55:51', '2026-04-08 11:55:50');
INSERT INTO `t_metric_event` VALUES (7, 'QUESTIONNAIRE_SUBMITTED', 7, 4, NULL, '{\"source\": \"feedback\"}', '2026-04-08 11:55:51', '2026-04-08 11:55:50');
INSERT INTO `t_metric_event` VALUES (8, 'DIAGNOSIS_SUBMITTED', 7, 5, NULL, '{\"taskNo\": \"DG20260408650123\"}', '2026-04-08 11:55:51', '2026-04-08 11:55:50');

-- ----------------------------
-- Table structure for t_skill_tag
-- ----------------------------
DROP TABLE IF EXISTS `t_skill_tag`;
CREATE TABLE `t_skill_tag`  (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '技能ID',
  `skill_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '技能编码',
  `skill_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '技能名称',
  `normalized_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '标准化技能名',
  `category` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '技能分类',
  `synonyms_json` json NULL COMMENT '同义词列表',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态：1可用 0停用',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_skill_name`(`skill_name` ASC) USING BTREE,
  UNIQUE INDEX `uk_skill_code`(`skill_code` ASC) USING BTREE,
  INDEX `idx_skill_category`(`category` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 41 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '技能标签词表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of t_skill_tag
-- ----------------------------
INSERT INTO `t_skill_tag` VALUES (1, 'LANG-JAVA', 'Java', 'Java', '编程语言', '[\"JDK\", \"J2SE\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (2, 'LANG-PYTHON', 'Python', 'Python', '编程语言', '[\"Python3\", \"py\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (3, 'LANG-GO', 'Go', 'Go', '编程语言', '[\"Golang\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (4, 'LANG-CPP', 'C++', 'C++', '编程语言', '[\"CPP\", \"C Plus Plus\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (5, 'LANG-JS', 'JavaScript', 'JavaScript', '编程语言', '[\"JS\", \"ES6\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (6, 'LANG-TS', 'TypeScript', 'TypeScript', '编程语言', '[\"TS\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (7, 'FW-SPRING-BOOT', 'Spring Boot', 'Spring Boot', '框架/库', '[\"SpringBoot\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (8, 'FW-SPRING-CLOUD', 'Spring Cloud', 'Spring Cloud', '框架/库', '[\"SpringCloud\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (9, 'FW-VUE', 'Vue3', 'Vue3', '框架/库', '[\"Vue\", \"Vue.js\", \"Vue 3\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (10, 'FW-REACT', 'React', 'React', '框架/库', '[\"React.js\", \"ReactJS\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (11, 'FW-MYBATIS', 'MyBatis-Plus', 'MyBatis-Plus', '框架/库', '[\"MyBatis Plus\", \"MP\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (12, 'FW-PYTORCH', 'PyTorch', 'PyTorch', '框架/库', '[\"torch\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (13, 'FW-TENSORFLOW', 'TensorFlow', 'TensorFlow', '框架/库', '[\"TF\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (14, 'DB-MYSQL', 'MySQL', 'MySQL', '数据库', '[\"Mysql\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (15, 'DB-REDIS', 'Redis', 'Redis', '数据库', '[\"redis cluster\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (16, 'DB-MONGODB', 'MongoDB', 'MongoDB', '数据库', '[\"mongo\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (17, 'DB-HIVE', 'Hive', 'Hive', '数据库', '[\"Apache Hive\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (18, 'DB-KAFKA', 'Kafka', 'Kafka', '数据库', '[\"Apache Kafka\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (19, 'TOOL-DOCKER', 'Docker', 'Docker', '工具/平台', '[\"container\", \"容器\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (20, 'TOOL-K8S', 'Kubernetes', 'Kubernetes', '工具/平台', '[\"K8s\", \"k8s\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (21, 'TOOL-LINUX', 'Linux', 'Linux', '工具/平台', '[\"CentOS\", \"Ubuntu\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (22, 'TOOL-GIT', 'Git', 'Git', '工具/平台', '[\"GitHub\", \"GitLab\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (23, 'TOOL-JENKINS', 'Jenkins', 'Jenkins', '工具/平台', '[\"CI/CD\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (24, 'TOOL-FIGMA', 'Figma', 'Figma', '工具/平台', '[]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (25, 'TOOL-VITE', 'Vite', 'Vite', '工具/平台', '[]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (26, 'TOOL-NODEJS', 'Node.js', 'Node.js', '工具/平台', '[\"NodeJS\", \"node\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (27, 'TOOL-WEBPACK', 'Webpack', 'Webpack', '工具/平台', '[]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (28, 'TOOL-SPARK', 'Spark', 'Spark', '工具/平台', '[\"Apache Spark\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (29, 'TOOL-FLINK', 'Flink', 'Flink', '工具/平台', '[\"Apache Flink\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (30, 'TOOL-HADOOP', 'Hadoop', 'Hadoop', '工具/平台', '[\"Apache Hadoop\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (31, 'TOOL-PROMETHEUS', 'Prometheus', 'Prometheus', '工具/平台', '[\"Prom\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (32, 'TOOL-TERRAFORM', 'Terraform', 'Terraform', '工具/平台', '[\"tf\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (33, 'TOOL-SELENIUM', 'Selenium', 'Selenium', '工具/平台', '[]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (34, 'TOOL-JMETER', 'JMeter', 'JMeter', '工具/平台', '[\"Apache JMeter\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (35, 'TOOL-AXURE', 'Axure', 'Axure', '工具/平台', '[\"Axure RP\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (36, 'SOFT-MICROSERVICE', 'Microservice', '微服务', '架构/方法论', '[\"微服务\", \"Microservices\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (37, 'SOFT-DATA-ANALYSIS', '数据分析', '数据分析', '软技能', '[\"Data Analysis\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (38, 'SOFT-USER-RESEARCH', '用户调研', '用户调研', '软技能', '[\"User Research\", \"用户研究\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (39, 'SOFT-AB-TEST', 'A/B Testing', 'A/B测试', '软技能', '[\"AB测试\", \"A/B测试\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_skill_tag` VALUES (40, 'SOFT-PROJECT-MGMT', '项目管理', '项目管理', '软技能', '[\"Project Management\"]', 1, '2026-04-24 09:53:43', '2026-04-24 09:53:43');

-- ----------------------------
-- Table structure for t_user
-- ----------------------------
DROP TABLE IF EXISTS `t_user`;
CREATE TABLE `t_user`  (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '手机号（登录账号）',
  `password_hash` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '密码哈希（BCrypt）',
  `nickname` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '昵称',
  `avatar_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '头像URL',
  `career_stage` tinyint NOT NULL DEFAULT 0 COMMENT '职业阶段：0未知 1应届/0-1年 2 1-3年',
  `current_city` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '当前所在城市',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '账号状态：1正常 0禁用',
  `role` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'ROLE_USER' COMMENT '角色标识，支持逗号分隔多角色',
  `last_login_at` datetime NULL DEFAULT NULL COMMENT '最后登录时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否 1是',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_phone`(`phone` ASC) USING BTREE,
  INDEX `idx_user_status_created`(`status` ASC, `created_at` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户主表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of t_user
-- ----------------------------
INSERT INTO `t_user` VALUES (1, '18835012722', '$2a$10$tILan/2kl1Rst2t0AQlyUe7tE/Kuk.kW9Zi/tRDlW31kkQlbGXWiW', 'third-round-user', NULL, 0, NULL, 1, 'ROLE_USER', '2026-04-08 11:45:08', '2026-04-08 11:45:07', '2026-04-08 11:45:08', 0);
INSERT INTO `t_user` VALUES (2, '15256806492', '$2a$10$vGvYPDPeQAF4JlKLmHl9MOA2lkwklBqChr5ItQ.72xUkWWQJJurFK', 'third-round-user', NULL, 0, NULL, 1, 'ROLE_USER', '2026-04-08 11:46:04', '2026-04-08 11:46:04', '2026-04-08 11:46:04', 0);
INSERT INTO `t_user` VALUES (3, '15791073480', '$2a$10$bayqRfa7VWK.qwOy40YQv.AOV1lPpogUh5cN4UXHZdvpJ/n88j0YW', 'third-round-user', NULL, 0, NULL, 1, 'ROLE_USER', '2026-04-08 11:49:20', '2026-04-08 11:49:19', '2026-04-08 11:49:20', 0);
INSERT INTO `t_user` VALUES (4, '13798403582', '$2a$10$AXD6C7knLMNkaxT0/mfj7eNONmYYxwLiOPvxX6qXavlPdaAWuk0O2', 'third-round-user', NULL, 0, NULL, 1, 'ROLE_USER', '2026-04-08 11:50:45', '2026-04-08 11:50:45', '2026-04-08 11:50:45', 0);
INSERT INTO `t_user` VALUES (5, '16014803133', '$2a$10$3Jo2C.jpV4GFKoJv94rc9u8KMUvTV1ZdpQ.CqWc81JxeF4yiPJXJi', 'u', NULL, 0, NULL, 1, 'ROLE_USER', '2026-04-08 11:52:18', '2026-04-08 11:52:17', '2026-04-08 11:52:17', 0);
INSERT INTO `t_user` VALUES (6, '14574281513', '$2a$10$ES79UmsRudTZD4ruFb2.iucFtVrIEG2NXJ4VFndfBQg/W1AQa7EW.', 'third-round-user', NULL, 0, NULL, 1, 'ROLE_USER', '2026-04-08 11:53:35', '2026-04-08 11:53:34', '2026-04-08 11:53:35', 0);
INSERT INTO `t_user` VALUES (7, '14843106458', '$2a$10$Ff4FKa4SfwdKwTxhBvbEsO4VY7n2G9klQcuQr0N9g8sbnCYdiOpmK', 'third-round-user', NULL, 0, NULL, 1, 'ROLE_USER', '2026-04-08 11:55:50', '2026-04-08 11:55:49', '2026-04-08 11:55:49', 0);

-- ----------------------------
-- Table structure for t_user_favorite_job
-- ----------------------------
DROP TABLE IF EXISTS `t_user_favorite_job`;
CREATE TABLE `t_user_favorite_job`  (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  `user_id` bigint UNSIGNED NOT NULL COMMENT '用户ID',
  `job_id` bigint UNSIGNED NOT NULL COMMENT '职位ID',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_favorite_user_job`(`user_id` ASC, `job_id` ASC) USING BTREE,
  INDEX `idx_favorite_user_created`(`user_id` ASC, `created_at` ASC) USING BTREE,
  INDEX `idx_favorite_job`(`job_id` ASC) USING BTREE,
  CONSTRAINT `fk_favorite_job_id` FOREIGN KEY (`job_id`) REFERENCES `t_job` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_favorite_user_id` FOREIGN KEY (`user_id`) REFERENCES `t_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户收藏职位表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of t_user_favorite_job
-- ----------------------------
INSERT INTO `t_user_favorite_job` VALUES (1, 3, 1, '2026-04-21 09:00:00');
INSERT INTO `t_user_favorite_job` VALUES (2, 3, 3, '2026-04-21 10:00:00');
INSERT INTO `t_user_favorite_job` VALUES (3, 3, 11, '2026-04-22 14:00:00');
INSERT INTO `t_user_favorite_job` VALUES (4, 3, 31, '2026-04-22 15:00:00');
INSERT INTO `t_user_favorite_job` VALUES (5, 3, 5, '2026-04-23 09:00:00');
INSERT INTO `t_user_favorite_job` VALUES (6, 7, 2, '2026-04-21 11:00:00');
INSERT INTO `t_user_favorite_job` VALUES (7, 7, 12, '2026-04-22 09:00:00');
INSERT INTO `t_user_favorite_job` VALUES (8, 7, 21, '2026-04-22 10:00:00');
INSERT INTO `t_user_favorite_job` VALUES (9, 7, 41, '2026-04-23 14:00:00');
INSERT INTO `t_user_favorite_job` VALUES (10, 7, 61, '2026-04-23 15:00:00');

-- ----------------------------
-- Table structure for t_user_preference
-- ----------------------------
DROP TABLE IF EXISTS `t_user_preference`;
CREATE TABLE `t_user_preference`  (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint UNSIGNED NOT NULL COMMENT '用户ID',
  `preferred_cities` json NULL COMMENT '偏好城市列表',
  `preferred_job_types` json NULL COMMENT '偏好岗位类型列表',
  `expected_salary_min` int NULL DEFAULT NULL COMMENT '期望最低月薪（元）',
  `expected_salary_max` int NULL DEFAULT NULL COMMENT '期望最高月薪（元）',
  `preferred_skills` json NULL COMMENT '偏好技能标签列表',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_pref_user_id`(`user_id` ASC) USING BTREE,
  CONSTRAINT `fk_user_pref_user_id` FOREIGN KEY (`user_id`) REFERENCES `t_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户偏好配置表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of t_user_preference
-- ----------------------------
INSERT INTO `t_user_preference` VALUES (1, 3, '[\"杭州\", \"深圳\"]', '[\"后端\", \"全栈\"]', 15000, 35000, '[\"Java\", \"Spring Boot\", \"MySQL\", \"Redis\"]', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_user_preference` VALUES (2, 7, '[\"北京\", \"上海\"]', '[\"后端\", \"算法\"]', 20000, 40000, '[\"Java\", \"Python\", \"Spring Boot\"]', '2026-04-24 09:53:43', '2026-04-24 09:53:43');
INSERT INTO `t_user_preference` VALUES (3, 1, '[\"广州\", \"深圳\"]', '[\"前端\", \"全栈\"]', 12000, 25000, '[\"Vue3\", \"React\", \"TypeScript\"]', '2026-04-24 09:53:43', '2026-04-24 09:53:43');

SET FOREIGN_KEY_CHECKS = 1;
