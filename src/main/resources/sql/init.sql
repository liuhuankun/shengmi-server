-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS shengmi CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE shengmi;

-- 创建用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) NOT NULL DEFAULT '' COMMENT '用户名',
    email VARCHAR(100) NOT NULL DEFAULT '' COMMENT '邮箱',
    password VARCHAR(255) NOT NULL DEFAULT '' COMMENT '密码(加密存储)',
    status TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_email (email),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 插入测试数据(使用MD5加密密码)
INSERT INTO users (username, email, password) VALUES 
('admin', 'admin@shengmi.com', MD5('admin123')),
('user1', 'user1@shengmi.com', MD5('user123')),
('test', 'test@shengmi.com', MD5('test123'))
ON DUPLICATE KEY UPDATE username=username;