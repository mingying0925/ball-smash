-- 羽毛球馆预约管理系统数据库脚本

-- 创建数据库
CREATE DATABASE IF NOT EXISTS ball_court CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE ball_court;

-- 创建管理员表
CREATE TABLE IF NOT EXISTS admin (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

-- 创建场地表
CREATE TABLE IF NOT EXISTS `court` (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    `status` TINYINT DEFAULT 0 COMMENT '0-可用，1-维护中'
);

-- 创建预约表
CREATE TABLE IF NOT EXISTS booking (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    court_id BIGINT NOT NULL,
    booking_date DATE NOT NULL,
    time_slot VARCHAR(255) NOT NULL,
    booker_name VARCHAR(255) NOT NULL,
    phone VARCHAR(255) NOT NULL,
    booking_status TINYINT DEFAULT 0 COMMENT '0-正常，1-已取消',
    original_price INT DEFAULT 0,
    discount_rate TINYINT DEFAULT 100,
    final_price INT DEFAULT 0,
    payment_status TINYINT DEFAULT 0,
    created_at DATETIME,
    UNIQUE KEY uk_court_date_time_slot (court_id, booking_date, time_slot),
    FOREIGN KEY (court_id) REFERENCES `court`(id)
);

-- 插入测试数据
-- 注意：默认管理员账号由 DataInitializer 启动时自动创建
--       密码从配置项 app.admin.initial-password 读取（dev: admin@2026；prod: 必须通过环境变量 APP_ADMIN_INITIAL_PASSWORD 注入）
--       未配置时将随机生成 16 位强密码并一次性打印到启动日志

-- 5个场地
INSERT INTO `court` (name, `status`) VALUES ('1号场', 0);
INSERT INTO `court` (name, `status`) VALUES ('2号场', 0);
INSERT INTO `court` (name, `status`) VALUES ('3号场', 0);
INSERT INTO `court` (name, `status`) VALUES ('4号场', 0);
INSERT INTO `court` (name, `status`) VALUES ('5号场', 0);

-- 测试预约数据
INSERT INTO booking (court_id, booking_date, time_slot, booker_name, phone, booking_status, created_at) 
VALUES (1, CURDATE(), '9:00-10:00', '张三', '13800138000', 0, NOW());

INSERT INTO booking (court_id, booking_date, time_slot, booker_name, phone, booking_status, created_at) 
VALUES (2, CURDATE(), '10:00-11:00', '李四', '13900139000', 0, NOW());

INSERT INTO booking (court_id, booking_date, time_slot, booker_name, phone, booking_status, created_at) 
VALUES (3, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '11:00-12:00', '王五', '13700137000', 0, NOW());
