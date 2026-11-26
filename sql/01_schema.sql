-- ============================================================
-- 矿大外卖你知我知 · 点评系统
-- 数据库结构（MySQL 8.0+）
-- 执行方式：mysql -uroot -p < 01_schema.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS comment_together
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE comment_together;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE TABLE IF NOT EXISTS app_user (
    uid         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户唯一标识',
    username    VARCHAR(32)  NOT NULL COMMENT '登录名',
    password    VARCHAR(100) NOT NULL COMMENT 'BCrypt 密码',
    nickname    VARCHAR(32)  NOT NULL COMMENT '昵称',
    avatar      VARCHAR(500) DEFAULT NULL COMMENT '头像地址',
    role        ENUM('USER', 'ADMIN') NOT NULL DEFAULT 'USER' COMMENT '角色',
    status      ENUM('NORMAL', 'ANONYMIZED') NOT NULL DEFAULT 'NORMAL' COMMENT '账号状态',
    security_question ENUM('STUDENT_ID', 'CUSTOM') DEFAULT NULL COMMENT '密保问题类型',
    security_code_hash VARCHAR(100) DEFAULT NULL COMMENT '密保码 BCrypt 哈希',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (uid),
    UNIQUE KEY uk_user_username (username),
    KEY idx_user_role_status (role, status),
    KEY idx_user_created (created_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户表';

CREATE TABLE IF NOT EXISTS merchant (
    sid         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '商家唯一标识',
    name        VARCHAR(60)  NOT NULL COMMENT '商家名称',
    image       VARCHAR(500) DEFAULT NULL COMMENT '商家图片',
    description VARCHAR(200) DEFAULT NULL COMMENT '商家简介',
    category    VARCHAR(20)  DEFAULT NULL COMMENT '商家分类',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (sid),
    UNIQUE KEY uk_merchant_name (name),
    KEY idx_merchant_created (created_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '商家表';

CREATE TABLE IF NOT EXISTS post (
    pid         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '帖子唯一标识',
    uid         BIGINT       NOT NULL COMMENT '发帖用户',
    sid         BIGINT       DEFAULT NULL COMMENT '关联商家',
    title       VARCHAR(80)  NOT NULL COMMENT '标题',
    content     TEXT         NOT NULL COMMENT '正文',
    rating      TINYINT      NOT NULL COMMENT '星级 1-5',
    images      JSON         DEFAULT NULL COMMENT '图片地址数组',
    deleted     TINYINT      NOT NULL DEFAULT 0 COMMENT '0 正常 1 已删除',
    featured    TINYINT      NOT NULL DEFAULT 0 COMMENT '0 普通 1 站长精选',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (pid),
    KEY idx_post_uid (uid),
    KEY idx_post_sid (sid),
    KEY idx_post_created (created_at),
    KEY idx_post_deleted_created (deleted, created_at),
    KEY idx_post_featured_created (featured, created_at),
    CONSTRAINT fk_post_user FOREIGN KEY (uid) REFERENCES app_user (uid) ON DELETE CASCADE,
    CONSTRAINT fk_post_merchant FOREIGN KEY (sid) REFERENCES merchant (sid) ON DELETE SET NULL,
    CONSTRAINT chk_post_rating CHECK (rating BETWEEN 1 AND 5)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '点评帖子表';

CREATE TABLE IF NOT EXISTS comment (
    cid         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '评论唯一标识',
    pid         BIGINT       NOT NULL COMMENT '所属帖子',
    uid         BIGINT       NOT NULL COMMENT '评论用户',
    content     VARCHAR(500) NOT NULL COMMENT '评论内容',
    deleted     TINYINT      NOT NULL DEFAULT 0 COMMENT '0 正常 1 已删除',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (cid),
    KEY idx_comment_pid (pid, created_at),
    KEY idx_comment_uid (uid),
    CONSTRAINT fk_comment_post FOREIGN KEY (pid) REFERENCES post (pid) ON DELETE CASCADE,
    CONSTRAINT fk_comment_user FOREIGN KEY (uid) REFERENCES app_user (uid) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '评论表';

SET FOREIGN_KEY_CHECKS = 1;
