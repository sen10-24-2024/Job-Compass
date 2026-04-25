-- 变更目的：为诊断请求幂等增加数据库级唯一约束
-- 影响范围：t_diagnosis_task
-- 回滚方案：ALTER TABLE t_diagnosis_task DROP INDEX uk_diag_request_hash;

UPDATE t_diagnosis_task t
JOIN (
    SELECT d.id
    FROM t_diagnosis_task d
    JOIN (
        SELECT user_id, request_hash, MIN(id) AS keep_id
        FROM t_diagnosis_task
        WHERE request_hash IS NOT NULL
        GROUP BY user_id, request_hash
        HAVING COUNT(*) > 1
    ) dup
        ON dup.user_id = d.user_id
       AND dup.request_hash = d.request_hash
    WHERE d.id <> dup.keep_id
) conflict_rows
    ON conflict_rows.id = t.id
SET t.request_hash = SHA2(CONCAT(t.request_hash, '|', t.id), 256);

SET @idx_exists := (
    SELECT COUNT(*)
    FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 't_diagnosis_task'
      AND INDEX_NAME = 'uk_diag_request_hash'
);

SET @ddl := IF(
    @idx_exists = 0,
    'ALTER TABLE t_diagnosis_task ADD UNIQUE KEY uk_diag_request_hash (user_id, request_hash)',
    'SELECT 1'
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
