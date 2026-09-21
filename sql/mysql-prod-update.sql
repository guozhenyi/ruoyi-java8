-- =============================================================================
-- 线上增量更新脚本（幂等 / 可重复执行）
--
-- 执行时机：需要把表结构/数据变更同步到已有库时，手动执行
-- 手动执行：mysql -h <host> -uroot -p < mysql-prod-update.sql
--
-- 书写约定：
--   1. 每条变更加一个区块，区块头写明【日期 + 变更内容】，区块内是实际执行的 SQL
--   2. 新区块一律追加到文件末尾（按时间正序），不要回头修改已执行过的历史区块
--   3. 语句必须可重复执行：
--        改值：UPDATE ... WHERE 旧值（已改过则不命中，空跑）
--        插数：INSERT ... ON DUPLICATE KEY UPDATE 或 WHERE NOT EXISTS
--        建表：CREATE TABLE IF NOT EXISTS
--   4. 不写 DROP TABLE / TRUNCATE 等破坏性语句
-- =============================================================================

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS `origin-data` DEFAULT CHARACTER SET utf8mb4 COLLATE 'utf8mb4_unicode_ci';

USE `origin-data`;
