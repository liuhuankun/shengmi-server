-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS shengmi CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE shengmi;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) NOT NULL DEFAULT '' COMMENT '用户名',
    email VARCHAR(100) NOT NULL DEFAULT '' COMMENT '邮箱',
    password VARCHAR(255) NOT NULL DEFAULT '' COMMENT '密码(加密存储)',
    nickname VARCHAR(50) NOT NULL DEFAULT '' COMMENT '昵称',
    avatar_url VARCHAR(255) NOT NULL DEFAULT '' COMMENT '头像URL',
    phone VARCHAR(20) NOT NULL DEFAULT '' COMMENT '手机号',
    gender TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '性别:0-未知,1-男,2-女',
    status TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_email (email),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 菜谱分类表
CREATE TABLE IF NOT EXISTS recipe_categories (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '分类ID',
    name VARCHAR(50) NOT NULL DEFAULT '' COMMENT '分类名称',
    description VARCHAR(255) NOT NULL DEFAULT '' COMMENT '分类描述',
    icon_url VARCHAR(255) NOT NULL DEFAULT '' COMMENT '分类图标',
    sort_order INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '排序',
    status TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_status (status),
    INDEX idx_sort_order (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='菜谱分类表';

-- 菜谱表
CREATE TABLE IF NOT EXISTS recipes (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '菜谱ID',
    title VARCHAR(100) NOT NULL DEFAULT '' COMMENT '菜谱标题',
    description TEXT COMMENT '菜谱描述',
    cover_image VARCHAR(255) NOT NULL DEFAULT '' COMMENT '封面图片',
    ingredients TEXT COMMENT '食材列表(JSON格式)',
    steps TEXT COMMENT '制作步骤(JSON格式)',
    difficulty TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '难度:1-简单,2-中等,3-困难',
    cook_time INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '制作时间(分钟)',
    servings TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '份数',
    category_id BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '分类ID',
    user_id BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '创建用户ID',
    like_count INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '点赞数',
    collect_count INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '收藏数',
    view_count INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '浏览数',
    status TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '状态:0-草稿,1-发布,2-下架',
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_category_id (category_id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time),
    INDEX idx_like_count (like_count),
    INDEX idx_collect_count (collect_count)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='菜谱表';

-- 用户收藏表
CREATE TABLE IF NOT EXISTS user_collections (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '收藏ID',
    user_id BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '用户ID',
    recipe_id BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '菜谱ID',
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    UNIQUE KEY uk_user_recipe (user_id, recipe_id),
    INDEX idx_user_id (user_id),
    INDEX idx_recipe_id (recipe_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户收藏表';

-- 用户点赞表
CREATE TABLE IF NOT EXISTS user_likes (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '点赞ID',
    user_id BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '用户ID',
    recipe_id BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '菜谱ID',
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
    UNIQUE KEY uk_user_recipe (user_id, recipe_id),
    INDEX idx_user_id (user_id),
    INDEX idx_recipe_id (recipe_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户点赞表';

-- 菜谱评论表
CREATE TABLE IF NOT EXISTS recipe_comments (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '评论ID',
    recipe_id BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '菜谱ID',
    user_id BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '用户ID',
    content TEXT COMMENT '评论内容',
    parent_id BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '父评论ID',
    status TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '状态:0-删除,1-正常',
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_recipe_id (recipe_id),
    INDEX idx_user_id (user_id),
    INDEX idx_parent_id (parent_id),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='菜谱评论表';

-- 插入测试数据

-- 插入用户测试数据
INSERT INTO users (username, email, password, nickname, avatar_url) VALUES 
('admin', 'admin@shengmi.com', MD5('admin123'), '管理员', 'https://example.com/avatar1.jpg'),
('user1', 'user1@shengmi.com', MD5('user123'), '美食达人', 'https://example.com/avatar2.jpg'),
('chef', 'chef@shengmi.com', MD5('chef123'), '大厨师', 'https://example.com/avatar3.jpg')
ON DUPLICATE KEY UPDATE username=username;

-- 插入分类测试数据
INSERT INTO recipe_categories (name, description, icon_url, sort_order) VALUES 
('家常菜', '简单易做的家常菜谱', 'https://example.com/icon1.png', 1),
('川菜', '麻辣鲜香的川菜', 'https://example.com/icon2.png', 2),
('粤菜', '清淡鲜美的粤菜', 'https://example.com/icon3.png', 3),
('甜品', '美味的甜品制作', 'https://example.com/icon4.png', 4),
('汤品', '营养丰富的汤品', 'https://example.com/icon5.png', 5);

-- 插入菜谱测试数据
INSERT INTO recipes (title, description, cover_image, ingredients, steps, difficulty, cook_time, servings, category_id, user_id) VALUES 
('番茄炒蛋', '经典家常菜，简单易做', 'https://example.com/recipe1.jpg', 
 '[{"name":"鸡蛋","amount":"3个"},{"name":"番茄","amount":"2个"},{"name":"盐","amount":"适量"}]',
 '[{"step":1,"description":"鸡蛋打散，加盐调味"},{"step":2,"description":"番茄切块"},{"step":3,"description":"热锅炒蛋盛起"},{"step":4,"description":"炒番茄出汁，倒入鸡蛋炒匀"}]',
 1, 15, 2, 1, 2),
('宫保鸡丁', '经典川菜，麻辣鲜香', 'https://example.com/recipe2.jpg',
 '[{"name":"鸡胸肉","amount":"300g"},{"name":"花生米","amount":"100g"},{"name":"干辣椒","amount":"10个"}]',
 '[{"step":1,"description":"鸡肉切丁腌制"},{"step":2,"description":"花生米炸熟"},{"step":3,"description":"爆炒鸡丁"},{"step":4,"description":"加入调料炒匀"}]',
 2, 25, 3, 2, 1),
('红烧肉', '软糯香甜的红烧肉', 'https://example.com/recipe3.jpg',
 '[{"name":"五花肉","amount":"500g"},{"name":"冰糖","amount":"50g"},{"name":"生抽","amount":"3勺"}]',
 '[{"step":1,"description":"五花肉切块焯水"},{"step":2,"description":"炒糖色"},{"step":3,"description":"下肉块炒色"},{"step":4,"description":"加调料焖煮1小时"}]',
 2, 90, 4, 1, 3);