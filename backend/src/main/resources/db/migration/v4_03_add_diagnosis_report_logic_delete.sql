-- 变更目的：将诊断报告删除改为逻辑删除
-- 影响范围：t_diagnosis_report
-- 回滚方案：ALTER TABLE t_diagnosis_report DROP COLUMN is_deleted;

SET @col_exists := (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 't_diagnosis_report'
      AND COLUMN_NAME = 'is_deleted'
);

SET @ddl := IF(
    @col_exists = 0,
    'ALTER TABLE t_diagnosis_report ADD COLUMN is_deleted TINYINT NOT NULL DEFAULT 0 COMMENT ''逻辑删除：0未删 1已删''',
    'SELECT 1'
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @idx_exists := (
    SELECT COUNT(*)
    FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 't_diagnosis_report'
      AND INDEX_NAME = 'idx_diag_report_user_deleted_time'
);

SET @ddl_idx := IF(
    @idx_exists = 0,
    'ALTER TABLE t_diagnosis_report ADD KEY idx_diag_report_user_deleted_time (user_id, is_deleted, generated_at)',
    'SELECT 1'
);
PREPARE stmt_idx FROM @ddl_idx;
EXECUTE stmt_idx;
DEALLOCATE PREPARE stmt_idx;
