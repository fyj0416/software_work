-- 实验室设备管理系统数据库初始化脚本
-- MySQL 8.0

DROP DATABASE IF EXISTS lab_equipment;
CREATE DATABASE lab_equipment DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE lab_equipment;

-- 用户表
CREATE TABLE `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码（BCrypt加密）',
  `real_name` VARCHAR(50) NOT NULL COMMENT '真实姓名',
  `role` VARCHAR(20) NOT NULL COMMENT '角色：ADMIN/TEACHER/STUDENT',
  `email` VARCHAR(100) COMMENT '邮箱',
  `phone` VARCHAR(20) COMMENT '手机号',
  `status` TINYINT DEFAULT 1 COMMENT '状态：1启用 0禁用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 设备表
CREATE TABLE `device` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '设备ID',
  `name` VARCHAR(100) NOT NULL COMMENT '设备名称',
  `model` VARCHAR(100) COMMENT '型号',
  `specification` VARCHAR(200) COMMENT '规格',
  `purchase_date` DATE COMMENT '采购时间',
  `status` VARCHAR(20) NOT NULL DEFAULT 'IDLE' COMMENT '状态：IDLE闲置/IN_USE在用/SCRAPPED报废',
  `current_borrower_id` BIGINT COMMENT '当前借用人ID',
  `maintenance_cycle` INT DEFAULT 90 COMMENT '维护周期（天）',
  `next_maintenance_date` DATE COMMENT '下次维护日期',
  `location` VARCHAR(100) COMMENT '存放位置',
  `remark` TEXT COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`),
  KEY `idx_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备表';

-- 借用记录表
CREATE TABLE `borrow_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `device_id` BIGINT NOT NULL COMMENT '设备ID',
  `user_id` BIGINT NOT NULL COMMENT '借用人ID',
  `borrow_time` DATETIME COMMENT '借用时间',
  `expected_return_time` DATETIME NOT NULL COMMENT '预计归还时间',
  `actual_return_time` DATETIME COMMENT '实际归还时间',
  `purpose` VARCHAR(500) COMMENT '借用用途',
  `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING待审核/APPROVED已批准/REJECTED已拒绝/RETURNED已归还',
  `approve_user_id` BIGINT COMMENT '审核人ID',
  `approve_time` DATETIME COMMENT '审核时间',
  `reject_reason` VARCHAR(500) COMMENT '拒绝原因',
  `is_overdue` TINYINT DEFAULT 0 COMMENT '是否逾期：1是 0否',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_device_id` (`device_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='借用记录表';

-- 预约记录表
CREATE TABLE `reservation` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '预约ID',
  `device_id` BIGINT NOT NULL COMMENT '设备ID',
  `user_id` BIGINT NOT NULL COMMENT '预约人ID',
  `start_time` DATETIME NOT NULL COMMENT '预约开始时间',
  `end_time` DATETIME NOT NULL COMMENT '预约结束时间',
  `purpose` VARCHAR(500) COMMENT '预约用途',
  `status` VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE有效/CANCELLED已取消/COMPLETED已完成',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_device_id` (`device_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_time` (`start_time`, `end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约记录表';

-- 维护记录表
CREATE TABLE `maintenance_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '维护ID',
  `device_id` BIGINT NOT NULL COMMENT '设备ID',
  `maintenance_time` DATETIME NOT NULL COMMENT '维护时间',
  `maintenance_content` TEXT NOT NULL COMMENT '维护内容',
  `maintenance_person` VARCHAR(50) NOT NULL COMMENT '维护人员',
  `next_maintenance_date` DATE COMMENT '下次维护日期',
  `cost` DECIMAL(10,2) COMMENT '维护费用',
  `remark` TEXT COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_device_id` (`device_id`),
  KEY `idx_time` (`maintenance_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维护记录表';

-- 维修记录表
CREATE TABLE `repair_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '维修ID',
  `device_id` BIGINT NOT NULL COMMENT '设备ID',
  `fault_description` TEXT NOT NULL COMMENT '故障描述',
  `repair_plan` TEXT COMMENT '维修方案',
  `repair_result` TEXT COMMENT '维修结果',
  `repair_person` VARCHAR(50) NOT NULL COMMENT '维修人员',
  `repair_time` DATETIME NOT NULL COMMENT '维修时间',
  `cost` DECIMAL(10,2) COMMENT '维修费用',
  `remark` TEXT COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_device_id` (`device_id`),
  KEY `idx_time` (`repair_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维修记录表';

-- 插入示例数据
-- 用户数据（密码都是 123456，BCrypt加密后）
INSERT INTO `user` (`username`, `password`, `real_name`, `role`, `email`, `phone`) VALUES
('admin', '$2b$10$NG1a87uZDvglVQ1XOHQCqe7mRvn4a1xQSQz2vx9ImResGQIOkoPV', '系统管理员', 'ADMIN', 'admin@lab.com', '13800138000'),
('teacher1', '$2b$10$NG1a87uZDvglVQ1XOHQCqe7mRvn4a1xQSQz2vx9ImResGQIOkoPV', '张教授', 'TEACHER', 'zhang@lab.com', '13800138001'),
('teacher2', '$2b$10$NG1a87uZDvglVQ1XOHQCqe7mRvn4a1xQSQz2vx9ImResGQIOkoPV', '李老师', 'TEACHER', 'li@lab.com', '13800138002'),
('student1', '$2b$10$NG1a87uZDvglVQ1XOHQCqe7mRvn4a1xQSQz2vx9ImResGQIOkoPV', '王同学', 'STUDENT', 'wang@lab.com', '13800138003'),
('student2', '$2b$10$NG1a87uZDvglVQ1XOHQCqe7mRvn4a1xQSQz2vx9ImResGQIOkoPV', '刘同学', 'STUDENT', 'liu@lab.com', '13800138004');

-- 设备数据
INSERT INTO `device` (`name`, `model`, `specification`, `purchase_date`, `status`, `maintenance_cycle`, `next_maintenance_date`, `location`) VALUES
('高性能示波器', 'DS1104Z', '100MHz 4通道', '2023-01-15', 'IDLE', 90, '2026-07-20', 'A101实验室'),
('数字万用表', 'UT61E', '22000计数', '2023-03-20', 'IDLE', 180, '2026-09-16', 'A101实验室'),
('函数信号发生器', 'DG4162', '160MHz 双通道', '2023-05-10', 'IDLE', 90, '2026-08-08', 'A102实验室'),
('直流稳压电源', 'DP832', '三路输出 195W', '2023-06-01', 'IDLE', 180, '2026-11-28', 'A102实验室'),
('频谱分析仪', 'DSA815', '1.5GHz', '2023-08-15', 'IDLE', 60, '2026-06-14', 'A103实验室');

-- 借用记录示例数据
INSERT INTO `borrow_record` (`device_id`, `user_id`, `borrow_time`, `expected_return_time`, `actual_return_time`, `purpose`, `status`, `approve_user_id`, `approve_time`) VALUES
(1, 2, '2026-04-10 09:00:00', '2026-04-15 17:00:00', '2026-04-14 16:30:00', '电路分析实验', 'RETURNED', 1, '2026-04-10 09:30:00'),
(2, 4, '2026-04-18 10:00:00', '2026-04-20 17:00:00', NULL, '电子测量课程实验', 'APPROVED', 1, '2026-04-18 10:15:00');

-- 预约记录示例数据
INSERT INTO `reservation` (`device_id`, `user_id`, `start_time`, `end_time`, `purpose`, `status`) VALUES
(3, 3, '2026-04-25 09:00:00', '2026-04-25 17:00:00', '信号处理实验', 'ACTIVE');

-- 维护记录示例数据
INSERT INTO `maintenance_record` (`device_id`, `maintenance_time`, `maintenance_content`, `maintenance_person`, `next_maintenance_date`, `cost`) VALUES
(1, '2026-04-20 14:00:00', '校准探头，清洁屏幕，检查各功能模块', '技术部-陈工', '2026-07-20', 200.00),
(5, '2026-04-15 10:00:00', '频率校准，软件更新', '技术部-陈工', '2026-06-14', 300.00);

-- 维修记录示例数据
INSERT INTO `repair_record` (`device_id`, `fault_description`, `repair_plan`, `repair_result`, `repair_person`, `repair_time`, `cost`) VALUES
(2, '显示屏偶尔闪烁', '更换显示模块排线', '故障已排除，测试正常', '技术部-陈工', '2026-04-12 15:00:00', 150.00);
