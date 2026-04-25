-- 变更目的：为简历文本清理任务增加状态标记字段
-- 影响范围：t_diagnosis_task
-- 回滚方案：ALTER TABLE t_diagnosis_task DROP COLUMN is_resume_cleaned;

SET @col_exists := (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 't_diagnosis_task'
      AND COLUMN_NAME = 'is_resume_cleaned'
);

SET @ddl := IF(
    @col_exists = 0,
    'ALTER TABLE t_diagnosis_task ADD COLUMN is_resume_cleaned TINYINT NOT NULL DEFAULT 0 COMMENT ''简历是否已清理：0未清理 1已清理'' AFTER resume_text_expires_at',
    'SELECT 1'
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @idx_exists := (
    SELECT COUNT(*)
    FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 't_diagnosis_task'
      AND INDEX_NAME = 'idx_diag_resume_cleanup'
);

SET @ddl_idx := IF(
    @idx_exists = 0,
    'ALTER TABLE t_diagnosis_task ADD KEY idx_diag_resume_cleanup (is_resume_cleaned, resume_text_expires_at)',
    'SELECT 1'
);
PREPARE stmt_idx FROM @ddl_idx;
EXECUTE stmt_idx;
DEALLOCATE PREPARE stmt_idx;
