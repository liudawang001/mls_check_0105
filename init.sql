-- ============================================
-- 设计部工作量考核系统 - 数据库初始化脚本
-- 版本: v1.0
-- 创建日期: 2025-11-24
-- 数据库: MySQL 8.0+
-- 字符集: utf8mb4
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `test_01` 
DEFAULT CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

USE `test_01`;

-- ============================================
-- 1. 员工信息表 (employees)
-- ============================================
DROP TABLE IF EXISTS `employees`;
CREATE TABLE `employees` (
  `employee_id` INT NOT NULL AUTO_INCREMENT COMMENT '员工编号',
  `name` VARCHAR(50) NOT NULL COMMENT '姓名',
  `login_account` VARCHAR(50) NOT NULL COMMENT '登录账号',
  `password` VARCHAR(50) NOT NULL COMMENT '密码(明文存储)',
  `role` VARCHAR(20) NOT NULL DEFAULT 'employee' COMMENT '角色: employee/manager/admin',
  `remark` TEXT COMMENT '备注',
  `is_active` TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用: 0-禁用 1-启用',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`employee_id`),
  UNIQUE KEY `uk_login_account` (`login_account`),
  KEY `idx_role` (`role`),
  KEY `idx_is_active` (`is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='员工信息表';

-- ============================================
-- 2. 工作记录表 (work_records) - 合并任务和其他工作
-- ============================================
DROP TABLE IF EXISTS `work_records`;
CREATE TABLE `work_records` (
  `record_id` INT NOT NULL AUTO_INCREMENT COMMENT '记录编号',
  `employee_id` INT NOT NULL COMMENT '员工编号',
  `work_date` DATE NOT NULL COMMENT '工作日期',
  `is_other_work` TINYINT NOT NULL DEFAULT 0 COMMENT '是否为其他工作: 0-任务 1-其他工作',
  `other_work_content` TEXT COMMENT '其他工作内容(仅当is_other_work=1时有值)',
  `image_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '图片名(仅当is\\_other\\_work=0时有值)',
  `image_path` VARCHAR(255) COMMENT '图片存储路径(仅当is_other_work=0时有值)',
  `difficulty` DECIMAL(2,1) COMMENT '难度: 3.0/2.0/1.0(仅当is_other_work=0时有值)',
  `customer` VARCHAR(100) COMMENT '客户名称(仅当is_other_work=0时有值)',
  `order_type` VARCHAR(50) COMMENT '理单人员(仅当is_other_work=0时有值)',
  `pattern_type` VARCHAR(50) COMMENT '花型类型(仅当is_other_work=0时有值)',
  `process_type` VARCHAR(20) COMMENT '工艺: 活性/数码(仅当is_other_work=0时有值)',
  `remark` TEXT COMMENT '备注',
  `is_approved` TINYINT NOT NULL DEFAULT 0 COMMENT '是否已审核: 0-未审核 1-已审核',
  `approved_by` INT COMMENT '审核人员工编号',
  `approved_at` DATETIME COMMENT '审核时间',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`record_id`),
  KEY `idx_employee_id` (`employee_id`),
  KEY `idx_work_date` (`work_date`),
  KEY `idx_is_other_work` (`is_other_work`),
  KEY `idx_is_approved` (`is_approved`),
  KEY `idx_employee_date` (`employee_id`, `work_date`),
  KEY `idx_date_range` (`work_date`, `employee_id`, `is_approved`),
  KEY `idx_approval_date` (`is_approved`, `work_date`),
  CONSTRAINT `fk_work_records_employee` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_work_records_approver` FOREIGN KEY (`approved_by`) REFERENCES `employees` (`employee_id`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='工作记录表(包含任务和其他工作)';

-- ============================================
-- 3. 系统参数表 (system_params)
-- ============================================
DROP TABLE IF EXISTS `system_params`;
CREATE TABLE `system_params` (
  `param_id` INT NOT NULL AUTO_INCREMENT COMMENT '参数编号',
  `param_type` VARCHAR(50) NOT NULL COMMENT '参数类型: difficulty/pattern_type/order_type(理单人员)/process_type',
  `param_value` VARCHAR(100) NOT NULL COMMENT '参数值',
  `param_label` VARCHAR(100) NOT NULL COMMENT '参数显示名称',
  `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序顺序',
  `is_active` TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用: 0-禁用 1-启用',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`param_id`),
  KEY `idx_param_type` (`param_type`),
  KEY `idx_is_active` (`is_active`),
  UNIQUE KEY `uk_type_value` (`param_type`, `param_value`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统参数表';

-- ============================================
-- 4. 操作日志表 (operation_logs) - 可选
-- ============================================
DROP TABLE IF EXISTS `operation_logs`;
CREATE TABLE `operation_logs` (
  `log_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志编号',
  `employee_id` INT COMMENT '操作人员工编号',
  `operation_type` VARCHAR(50) NOT NULL COMMENT '操作类型: LOGIN/LOGOUT/CREATE/UPDATE/DELETE/APPROVE',
  `operation_module` VARCHAR(50) NOT NULL COMMENT '操作模块: AUTH/WORK_RECORD/APPROVAL/SYSTEM',
  `operation_desc` TEXT COMMENT '操作描述',
  `request_method` VARCHAR(10) COMMENT '请求方法: GET/POST/PUT/DELETE',
  `request_url` VARCHAR(255) COMMENT '请求URL',
  `request_params` TEXT COMMENT '请求参数(JSON格式)',
  `ip_address` VARCHAR(50) COMMENT 'IP地址',
  `user_agent` VARCHAR(500) COMMENT '用户代理',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '操作状态: 0-失败 1-成功',
  `error_message` TEXT COMMENT '错误信息',
  `execution_time` INT COMMENT '执行时间(毫秒)',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`log_id`),
  KEY `idx_employee_id` (`employee_id`),
  KEY `idx_operation_type` (`operation_type`),
  KEY `idx_operation_module` (`operation_module`),
  KEY `idx_created_at` (`created_at`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- ============================================
-- 5. 数据向量表 (data_vector)
-- ============================================
DROP TABLE IF EXISTS `data_vector`;
CREATE TABLE `data_vector`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `filename` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '图片名称',
  `color` blob NULL COMMENT 'color特征向量',
  `glcm` blob NULL COMMENT 'glcm特征向量',
  `lbp` blob NULL COMMENT 'lbp特征向量',
  `vgg` blob NULL COMMENT 'vgg特征向量',
  `vit` blob NULL COMMENT 'vit特征向量',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================
-- 初始化数据
-- ============================================

-- ============================================
-- 1. 初始化系统参数
-- ============================================

-- 难度系数
INSERT INTO `system_params` (`param_type`, `param_value`, `param_label`, `sort_order`, `is_active`) VALUES
('difficulty', '3.0', '困难', 1, 1),
('difficulty', '2.0', '中等', 2, 1),
('difficulty', '1.0', '简单', 3, 1);

-- 工艺类型
INSERT INTO `system_params` (`param_type`, `param_value`, `param_label`, `sort_order`, `is_active`) VALUES
('process_type', '活性', '活性', 1, 1),
('process_type', '数码', '数码', 2, 1);

-- 理单人员 (示例数据，根据实际业务调整)
INSERT INTO `system_params` (`param_type`, `param_value`, `param_label`, `sort_order`, `is_active`) VALUES
('order_type', '张理单', '张理单', 1, 1),
('order_type', '李理单', '李理单', 2, 1),
('order_type', '王理单', '王理单', 3, 1),
('order_type', '赵理单', '赵理单', 4, 1),
('order_type', '刘理单', '刘理单', 5, 1);

-- 花型类型 (示例数据，根据实际业务调整)
INSERT INTO `system_params` (`param_type`, `param_value`, `param_label`, `sort_order`, `is_active`) VALUES
('pattern_type', '几何图案', '几何图案', 1, 1),
('pattern_type', '花卉图案', '花卉图案', 2, 1),
('pattern_type', '抽象图案', '抽象图案', 3, 1),
('pattern_type', '动物图案', '动物图案', 4, 1),
('pattern_type', '风景图案', '风景图案', 5, 1),
('pattern_type', '卡通图案', '卡通图案', 6, 1),
('pattern_type', '民族图案', '民族图案', 7, 1),
('pattern_type', '条纹图案', '条纹图案', 8, 1),
('pattern_type', '格子图案', '格子图案', 9, 1),
('pattern_type', '其他', '其他', 10, 1);

-- ============================================
-- 2. 初始化默认用户账号
-- ============================================

-- 注意：密码为明文存储，默认密码为 "123456"
-- 实际使用时建议修改为更安全的密码

-- 系统管理员账号
INSERT INTO `employees` (`name`, `login_account`, `password`, `role`, `remark`, `is_active`) VALUES
('系统管理员', 'admin', '123456', 'admin', '系统默认管理员账号', 1);

-- 部门主管账号
INSERT INTO `employees` (`name`, `login_account`, `password`, `role`, `remark`, `is_active`) VALUES
('部门主管', 'manager', '123456', 'manager', '部门主管测试账号', 1);

-- 测试员工账号
INSERT INTO `employees` (`name`, `login_account`, `password`, `role`, `remark`, `is_active`) VALUES
('张三', 'zhangsan', '123456', 'employee', '设计部员工', 1),
('李四', 'lisi', '123456', 'employee', '设计部员工', 1),
('王五', 'wangwu', '123456', 'employee', '设计部员工', 1);

-- ============================================
-- 3. 插入测试数据 (可选，用于开发测试)
-- ============================================

-- 测试工作记录数据 - 任务类型
-- INSERT INTO `work_records` (`employee_id`, `work_date`, `is_other_work`, `image_path`, `difficulty`, `customer`, `order_type`, `pattern_type`, `process_type`, `remark`, `is_approved`) VALUES
-- (3, '2025-11-20', 0, '/uploads/2025/11/20/test1.jpg', 3.0, '客户A', '张理单', '几何图案', '活性', '测试任务1', 1),
-- (3, '2025-11-20', 0, '/uploads/2025/11/20/test2.jpg', 2.0, '客户B', '李理单', '花卉图案', '数码', '测试任务2', 1),
-- (4, '2025-11-21', 0, '/uploads/2025/11/21/test3.jpg', 2.0, '客户C', '王理单', '抽象图案', '活性', '测试任务3', 0),
-- (5, '2025-11-22', 0, '/uploads/2025/11/22/test4.jpg', 1.0, '客户D', '赵理单', '动物图案', '数码', '测试任务4', 0);

-- 测试工作记录数据 - 其他工作类型
-- INSERT INTO `work_records` (`employee_id`, `work_date`, `is_other_work`, `other_work_content`, `is_approved`) VALUES
-- (3, '2025-11-20', 1, '参加部门周会，讨论新项目方案', 1),
-- (4, '2025-11-21', 1, '新员工培训，讲解设计规范', 0),
-- (5, '2025-11-22', 1, '整理设计素材库', 0);

-- ============================================
-- 数据库初始化完成
-- ============================================

-- 查看表结构
-- SHOW TABLES;
-- DESCRIBE employees;
-- DESCRIBE work_records;
-- DESCRIBE system_params;
-- DESCRIBE operation_logs;

-- 查看初始化数据
-- SELECT * FROM employees;
-- SELECT * FROM system_params ORDER BY param_type, sort_order;

-- ============================================
-- 常用查询示例
-- ============================================

-- 1. 查询某员工某日期的工作量（仅统计任务）
-- SELECT
--     e.name AS employee_name,
--     w.work_date,
--     COUNT(w.record_id) AS task_count,
--     SUM(w.difficulty) AS total_workload
-- FROM work_records w
-- JOIN employees e ON w.employee_id = e.employee_id
-- WHERE w.employee_id = 3 AND w.work_date = '2025-11-20' AND w.is_other_work = 0
-- GROUP BY e.name, w.work_date;

-- 2. 查询待审核的工作记录列表
-- SELECT
--     w.record_id,
--     e.name AS employee_name,
--     w.work_date,
--     w.is_other_work,
--     CASE WHEN w.is_other_work = 1 THEN w.other_work_content ELSE w.customer END AS work_info,
--     w.difficulty,
--     w.created_at
-- FROM work_records w
-- JOIN employees e ON w.employee_id = e.employee_id
-- WHERE w.is_approved = 0
-- ORDER BY w.work_date DESC, w.created_at DESC;

-- 3. 统计某时间段内各员工的工作量（仅统计任务）
-- SELECT
--     e.employee_id,
--     e.name AS employee_name,
--     COUNT(w.record_id) AS task_count,
--     SUM(w.difficulty) AS total_workload,
--     AVG(w.difficulty) AS avg_difficulty
-- FROM employees e
-- LEFT JOIN work_records w ON e.employee_id = w.employee_id
--     AND w.work_date BETWEEN '2025-11-01' AND '2025-11-30'
--     AND w.is_approved = 1
--     AND w.is_other_work = 0
-- WHERE e.role = 'employee' AND e.is_active = 1
-- GROUP BY e.employee_id, e.name
-- ORDER BY total_workload DESC;

-- 4. 查询某员工的所有工作记录（包含任务和其他工作）
-- SELECT
--     w.record_id,
--     w.work_date,
--     w.is_other_work,
--     CASE
--         WHEN w.is_other_work = 1 THEN '其他工作'
--         ELSE '任务'
--     END AS work_type,
--     CASE
--         WHEN w.is_other_work = 1 THEN w.other_work_content
--         ELSE CONCAT(w.customer, ' - ', w.pattern_type)
--     END AS work_description,
--     w.difficulty,
--     w.is_approved
-- FROM work_records w
-- WHERE w.employee_id = 3
-- ORDER BY w.work_date DESC, w.created_at DESC;

-- 5. 查询系统参数
-- SELECT
--     param_type,
--     param_value,
--     param_label,
--     sort_order
-- FROM system_params
-- WHERE param_type = 'pattern_type' AND is_active = 1
-- ORDER BY sort_order;

-- ============================================
-- 性能优化建议
-- ============================================

-- 1. 定期分析表，优化查询性能
-- ANALYZE TABLE work_records;
-- ANALYZE TABLE employees;
-- ANALYZE TABLE system_params;

-- 2. 定期优化表，整理碎片
-- OPTIMIZE TABLE work_records;
-- OPTIMIZE TABLE employees;

-- 3. 查看索引使用情况
-- SHOW INDEX FROM work_records;
-- EXPLAIN SELECT * FROM work_records WHERE employee_id = 3 AND work_date = '2025-11-20';

-- ============================================
-- 备份与恢复
-- ============================================

-- 备份数据库
-- mysqldump -u root -p test_01 > test_01_backup_20251124.sql

-- 恢复数据库
-- mysql -u root -p test_01 < test_01_backup_20251124.sql

-- ============================================
-- 注意事项
-- ============================================
-- 1. 默认密码为 123456（明文存储），首次登录后请及时修改
-- 2. 生产环境部署前，请删除测试数据
-- 3. 建议定期备份数据库
-- 4. 根据实际业务需求调整系统参数数据
-- 5. 建议为数据库创建专用账号，不要使用root账号
-- 6. 生产环境建议开启慢查询日志，监控性能
-- 7. 注意：密码采用明文存储，请确保数据库访问安全

-- ============================================
-- 脚本结束
-- ============================================

