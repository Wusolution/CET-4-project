-- CET-4 背单词 数据库初始化脚本
-- 用法：mysql -u root -p < schema.sql  （或直接粘贴到 Navicat/DBeaver 执行）

CREATE DATABASE IF NOT EXISTS cet4_words DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cet4_words;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(32)  NOT NULL COMMENT '用户名',
    password    VARCHAR(64)  NOT NULL COMMENT '密码(SHA-256加盐哈希)',
    daily_target INT         NOT NULL DEFAULT 15 COMMENT '每日新词数量',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB COMMENT '用户表';

-- 单词表
CREATE TABLE IF NOT EXISTS word (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    word        VARCHAR(64)  NOT NULL COMMENT '单词',
    phonetic    VARCHAR(64)  DEFAULT NULL COMMENT '音标',
    meaning     VARCHAR(512) NOT NULL COMMENT '释义',
    book        VARCHAR(16)  NOT NULL DEFAULT 'CET4' COMMENT '所属词书：CET4 / CET6',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_word_book (word, book)
) ENGINE = InnoDB COMMENT '单词表';

-- 用户学习记录表(认识/不认识、收藏、学习次数、日期)
CREATE TABLE IF NOT EXISTS user_word (
    id               BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id          BIGINT      NOT NULL COMMENT '用户id',
    word_id          BIGINT      NOT NULL COMMENT '单词id',
    last_status      TINYINT     DEFAULT NULL COMMENT '最近一次作答：1认识 0不认识',
    favorite         TINYINT     NOT NULL DEFAULT 0 COMMENT '是否收藏 1是 0否',
    study_count      INT         NOT NULL DEFAULT 0 COMMENT '累计学习次数',
    first_study_date DATE        DEFAULT NULL COMMENT '首次学习日期',
    last_study_date  DATE        DEFAULT NULL COMMENT '最近学习日期',
    created_at       DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_word (user_id, word_id),
    KEY idx_user_status (user_id, last_status),
    KEY idx_user_favorite (user_id, favorite)
) ENGINE = InnoDB COMMENT '用户单词学习记录';
