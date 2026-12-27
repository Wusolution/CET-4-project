-- 词书功能迁移：word 表增加 book 字段（CET4 / CET6）
-- 用法：mysql -h 127.0.0.1 -P 3307 -uroot -proot -D cet4_words --default-character-set=utf8mb4 < sql/add-word-book.sql
USE cet4_words;

ALTER TABLE word
    ADD COLUMN book VARCHAR(16) NOT NULL DEFAULT 'CET4' COMMENT '所属词书：CET4 / CET6' AFTER meaning;

ALTER TABLE word DROP INDEX uk_word;
ALTER TABLE word ADD UNIQUE KEY uk_word_book (word, book);
