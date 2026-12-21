-- ============================================================
-- 校园二手交易平台 · 数据库初始化脚本（第 1 步：建库与建账号）
-- 适用：MySQL 8.0
-- 用法：mysql -u root -p < sql/01_init_database.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS campus_market
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

-- 应用专用账号（与 backend/src/main/resources/application.yml 保持一致）
CREATE USER IF NOT EXISTS 'market'@'localhost' IDENTIFIED BY 'market123';
CREATE USER IF NOT EXISTS 'market'@'%'         IDENTIFIED BY 'market123';
GRANT ALL PRIVILEGES ON campus_market.* TO 'market'@'localhost';
GRANT ALL PRIVILEGES ON campus_market.* TO 'market'@'%';
FLUSH PRIVILEGES;

USE campus_market;
-- 表结构由 sql/02_schema.sql 创建；
-- 也可以不执行 02，直接启动后端，由 Hibernate（ddl-auto: update）自动建表。
