-- ============================================================
-- 迁移脚本：帖子增加“站长精选”标记
-- 可重复执行；新建数据库在 01_schema.sql 中已包含该字段
-- ============================================================
USE comment_together;
SET NAMES utf8mb4;

SET @schema_name = DATABASE();

SET @has_featured = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @schema_name
      AND TABLE_NAME = 'post'
      AND COLUMN_NAME = 'featured'
);
SET @sql = IF(
    @has_featured = 0,
    'ALTER TABLE post ADD COLUMN featured TINYINT NOT NULL DEFAULT 0 COMMENT ''0 普通 1 站长精选'' AFTER deleted',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @has_index = (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = @schema_name
      AND TABLE_NAME = 'post'
      AND INDEX_NAME = 'idx_post_featured_created'
);
SET @sql = IF(
    @has_index = 0,
    'ALTER TABLE post ADD INDEX idx_post_featured_created (featured, created_at)',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
