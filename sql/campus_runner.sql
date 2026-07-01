-- 创建数据库
CREATE DATABASE IF NOT EXISTS campus_runner DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE campus_runner;

-- 用户表
CREATE TABLE IF NOT EXISTS user (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码（SHA-256加密）',
    phone VARCHAR(20) COMMENT '手机号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 订单表
CREATE TABLE IF NOT EXISTS `order` (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    user_id INT NOT NULL COMMENT '发布者用户ID',
    runner_id INT COMMENT '接单者用户ID',
    title VARCHAR(100) NOT NULL COMMENT '订单标题',
    description TEXT COMMENT '订单描述',
    reward DECIMAL(10,2) NOT NULL COMMENT '赏金',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '订单状态：PENDING-待接单，ACCEPTED-已接单，COMPLETED-已完成，CANCELLED-已取消',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    complete_time DATETIME COMMENT '完成时间',
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    FOREIGN KEY (runner_id) REFERENCES user(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 评价表
CREATE TABLE IF NOT EXISTS review (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '评价ID',
    order_id INT NOT NULL UNIQUE COMMENT '订单ID（唯一，一个订单只能有一个评价）',
    user_id INT NOT NULL COMMENT '评价者用户ID',
    rating INT NOT NULL COMMENT '评分（1-5）',
    comment TEXT COMMENT '评价内容',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (order_id) REFERENCES `order`(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价表';

-- 创建索引
CREATE INDEX idx_order_user_id ON `order`(user_id);
CREATE INDEX idx_order_runner_id ON `order`(runner_id);
CREATE INDEX idx_order_status ON `order`(status);
CREATE INDEX idx_review_order_id ON review(order_id);
CREATE INDEX idx_review_user_id ON review(user_id);