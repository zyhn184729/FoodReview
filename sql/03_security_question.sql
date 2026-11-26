-- ============================================================
-- 迁移脚本：为已有数据库补充密保问题字段
-- 可重复执行；新建数据库在 01_schema.sql 中已包含该字段
-- ============================================================
USE comment_together;
SET NAMES utf8mb4;

SET @schema_name = DATABASE();

SET @has_question = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @schema_name
      AND TABLE_NAME = 'app_user'
      AND COLUMN_NAME = 'security_question'
);
SET @sql = IF(
    @has_question = 0,
    'ALTER TABLE app_user ADD COLUMN security_question ENUM(''STUDENT_ID'', ''CUSTOM'') DEFAULT NULL COMMENT ''密保问题类型'' AFTER status',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @has_code = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @schema_name
      AND TABLE_NAME = 'app_user'
      AND COLUMN_NAME = 'security_code_hash'
);
SET @sql = IF(
    @has_code = 0,
    'ALTER TABLE app_user ADD COLUMN security_code_hash VARCHAR(100) DEFAULT NULL COMMENT ''密保码 BCrypt 哈希'' AFTER security_question',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 为内置示例用户补充密保：自定义密保码 cumt2026
UPDATE app_user
SET security_question = 'CUSTOM',
    security_code_hash = '$2b$10$yKra7wUvTadjOWQRvazugOwVHzDE7y2.HRzw8Yb9YNH5HW1PJRtdO'
WHERE role = 'USER'
  AND username IN ('xiaoyu', 'kanshan', 'tangyuan', 'ajie', 'mianmian', 'laoyu', 'nanguo')
  AND (security_question IS NULL OR security_code_hash IS NULL);
