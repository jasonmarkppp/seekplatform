-- ============================================================
-- V2升级：新增企业端 + 求职者端 相关表
-- ============================================================
USE employment_system;

-- -----------------------------------------------------------
-- 16. 企业信息表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS company;
CREATE TABLE company (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '企业ID',
    company_name VARCHAR(200) NOT NULL COMMENT '企业名称',
    credit_code VARCHAR(50) COMMENT '统一社会信用代码',
    industry VARCHAR(50) COMMENT '所属行业',
    scale VARCHAR(30) COMMENT '企业规模：微型/小型/中型/大型',
    nature VARCHAR(30) COMMENT '企业性质：国企/民企/外企/合资/其他',
    address VARCHAR(300) COMMENT '企业地址',
    city VARCHAR(100) COMMENT '所在城市',
    description TEXT COMMENT '企业简介',
    logo VARCHAR(500) COMMENT '企业Logo URL',
    website VARCHAR(200) COMMENT '官网地址',
    contact_person VARCHAR(50) COMMENT '联系人',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    contact_email VARCHAR(100) COMMENT '联系邮箱',
    status TINYINT DEFAULT 0 COMMENT '审核状态：0待审核 1已通过 2已拒绝',
    del_flag TINYINT DEFAULT 0 COMMENT '删除标志',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_company_name (company_name),
    INDEX idx_industry (industry),
    INDEX idx_city (city),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='企业信息表';

-- -----------------------------------------------------------
-- 17. 企业用户表（企业端登录账号）
-- -----------------------------------------------------------
DROP TABLE IF EXISTS company_user;
CREATE TABLE company_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '企业用户ID',
    company_id BIGINT NOT NULL COMMENT '所属企业ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(200) NOT NULL COMMENT '密码（BCrypt加密）',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    position VARCHAR(50) COMMENT '职务',
    status TINYINT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    del_flag TINYINT DEFAULT 0 COMMENT '删除标志',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_company_id (company_id),
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='企业用户表';

-- -----------------------------------------------------------
-- 18. 求职者账号表（求职者端登录账号，关联unemployed_person）
-- -----------------------------------------------------------
DROP TABLE IF EXISTS person_account;
CREATE TABLE person_account (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    person_id BIGINT COMMENT '关联人员ID（注册后完善资料时关联）',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(200) NOT NULL COMMENT '密码（BCrypt加密）',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    avatar VARCHAR(500) COMMENT '头像',
    status TINYINT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    del_flag TINYINT DEFAULT 0 COMMENT '删除标志',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_person_id (person_id),
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='求职者账号表';

-- -----------------------------------------------------------
-- 19. 求职申请表（求职者主动投递）
-- -----------------------------------------------------------
DROP TABLE IF EXISTS job_application;
CREATE TABLE job_application (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '申请ID',
    person_id BIGINT NOT NULL COMMENT '求职者人员ID',
    job_id BIGINT NOT NULL COMMENT '岗位ID',
    company_id BIGINT NOT NULL COMMENT '企业ID',
    cover_letter TEXT COMMENT '求职信/自我介绍',
    status TINYINT DEFAULT 0 COMMENT '状态：0待查看 1已查看 2邀请面试 3不合适 4已录用',
    company_remark VARCHAR(500) COMMENT '企业备注',
    apply_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '投递时间',
    view_time DATETIME COMMENT '查看时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_person_id (person_id),
    INDEX idx_job_id (job_id),
    INDEX idx_company_id (company_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='求职申请表';

-- -----------------------------------------------------------
-- 20. 面试邀约表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS interview_invite;
CREATE TABLE interview_invite (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    application_id BIGINT NOT NULL COMMENT '关联申请ID',
    person_id BIGINT NOT NULL COMMENT '求职者ID',
    company_id BIGINT NOT NULL COMMENT '企业ID',
    job_id BIGINT NOT NULL COMMENT '岗位ID',
    interview_time DATETIME COMMENT '面试时间',
    interview_address VARCHAR(300) COMMENT '面试地点',
    interview_type TINYINT DEFAULT 1 COMMENT '面试方式：1线下 2线上',
    contact_person VARCHAR(50) COMMENT '面试联系人',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    remark VARCHAR(500) COMMENT '备注说明',
    person_status TINYINT DEFAULT 0 COMMENT '求职者状态：0待确认 1已接受 2已拒绝',
    result TINYINT DEFAULT 0 COMMENT '面试结果：0待定 1通过 2未通过',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_application_id (application_id),
    INDEX idx_person_id (person_id),
    INDEX idx_company_id (company_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='面试邀约表';

-- -----------------------------------------------------------
-- 修改 job_post 表，增加企业ID关联
-- -----------------------------------------------------------
ALTER TABLE job_post ADD COLUMN company_id BIGINT COMMENT '企业ID' AFTER id;
ALTER TABLE job_post ADD INDEX idx_company_id (company_id);

-- -----------------------------------------------------------
-- 新增角色
-- -----------------------------------------------------------
INSERT INTO sys_role (id, role_name, role_key, sort, remark) VALUES
(5, '企业用户', 'company', 5, '企业端用户'),
(6, '求职者', 'seeker', 6, '待就业人员端用户');

-- -----------------------------------------------------------
-- 示例企业数据
-- -----------------------------------------------------------
INSERT INTO company (id, company_name, credit_code, industry, scale, nature, city, description, contact_person, contact_phone, status) VALUES
(1, '科技创新有限公司', '91110000MA01XXXXX', '互联网/IT', '中型', '民企', '北京', '专注于软件开发和技术服务的高新企业', '张经理', '13900001111', 1),
(2, '未来智造集团', '91110000MA02XXXXX', '制造业', '大型', '国企', '上海', '智能制造与自动化领域的龙头企业', '李总监', '13900002222', 1);

-- 示例企业账号（密码：123456）
INSERT INTO company_user (id, company_id, username, password, real_name, phone, position) VALUES
(1, 1, 'tech_hr', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '张招聘', '13900001111', 'HR主管'),
(2, 2, 'future_hr', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '李招聘', '13900002222', '人事经理');

-- 示例求职者账号（密码：123456）
INSERT INTO person_account (id, person_id, username, password, phone, email) VALUES
(1, NULL, 'seeker1', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '15800001111', 'seeker1@example.com'),
(2, NULL, 'seeker2', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '15800002222', 'seeker2@example.com');
