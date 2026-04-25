-- 变更目的：为用户增加角色字段，支撑 ADMIN 权限链路
-- 影响范围：t_user
-- 回滚方案：ALTER TABLE t_user DROP COLUMN role;

SET @col_exists := (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 't_user'
      AND COLUMN_NAME = 'role'
);

SET @ddl := IF(
    @col_exists = 0,
    'ALTER TABLE t_user ADD COLUMN role VARCHAR(32) NOT NULL DEFAULT ''ROLE_USER'' COMMENT ''角色标识，支持逗号分隔多角色'' AFTER status',
    'SELECT 1'
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

UPDATE t_user
SET role = 'ROLE_USER'
WHERE role IS NULL OR TRIM(role) = '';
