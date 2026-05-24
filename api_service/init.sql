-- 创建数据库
CREATE DATABASE IF NOT EXISTS `zhilv_yuntu` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `zhilv_yuntu`;

-- 创建行程表
CREATE TABLE IF NOT EXISTS `trips` (
    `trip_id` VARCHAR(50) NOT NULL COMMENT '行程唯一标识',
    `destination` VARCHAR(255) NOT NULL COMMENT '目的地',
    `summary` TEXT COMMENT '行程概述',
    `itinerary_data` LONGTEXT COMMENT '完整行程 JSON 数据',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`trip_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 如果后续需要扩展用户系统，可以参考以下表结构
CREATE TABLE IF NOT EXISTS `users` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `username` VARCHAR(50) NOT NULL UNIQUE,
    `password` VARCHAR(255) NOT NULL,
    `email` VARCHAR(100),
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
