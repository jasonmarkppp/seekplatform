-- ============================================================
-- 待就业人员信息管理系统 数据库初始化脚本
-- 数据库: employment_system
-- 字符集: utf8mb4
-- ============================================================

CREATE DATABASE IF NOT EXISTS employment_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE employment_system;

-- -----------------------------------------------------------
-- 1. 系统用户表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(200) NOT NULL COMMENT '密码（BCrypt加密）',
    nickname VARCHAR(50) COMMENT '昵称',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    avatar VARCHAR(500) COMMENT '头像URL',
    sex TINYINT DEFAULT 0 COMMENT '性别：0未知 1男 2女',
    dept_id BIGINT COMMENT '部门ID',
    status TINYINT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    del_flag TINYINT DEFAULT 0 COMMENT '删除标志：0未删除 1已删除',
    create_by VARCHAR(50) COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by VARCHAR(50) COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_username (username),
    INDEX idx_dept_id (dept_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- -----------------------------------------------------------
-- 2. 角色表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_key VARCHAR(50) NOT NULL UNIQUE COMMENT '角色标识',
    sort INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    del_flag TINYINT DEFAULT 0 COMMENT '删除标志',
    create_by VARCHAR(50) COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by VARCHAR(50) COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(500) COMMENT '备注'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- -----------------------------------------------------------
-- 3. 菜单表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '菜单ID',
    menu_name VARCHAR(50) NOT NULL COMMENT '菜单名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID',
    sort INT DEFAULT 0 COMMENT '排序',
    path VARCHAR(200) COMMENT '路由地址',
    component VARCHAR(200) COMMENT '组件路径',
    menu_type CHAR(1) COMMENT '菜单类型：M目录 C菜单 F按钮',
    perms VARCHAR(100) COMMENT '权限标识',
    icon VARCHAR(100) COMMENT '菜单图标',
    visible TINYINT DEFAULT 1 COMMENT '是否可见：0隐藏 1显示',
    status TINYINT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    del_flag TINYINT DEFAULT 0 COMMENT '删除标志',
    create_by VARCHAR(50) COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by VARCHAR(50) COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- -----------------------------------------------------------
-- 4. 用户角色关联表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- -----------------------------------------------------------
-- 5. 角色菜单关联表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
    role_id BIGINT NOT NULL COMMENT '角色ID',
    menu_id BIGINT NOT NULL COMMENT '菜单ID',
    PRIMARY KEY (role_id, menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- -----------------------------------------------------------
-- 6. 部门表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS sys_dept;
CREATE TABLE sys_dept (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '部门ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父部门ID',
    dept_name VARCHAR(100) NOT NULL COMMENT '部门名称',
    sort INT DEFAULT 0 COMMENT '排序',
    leader VARCHAR(50) COMMENT '负责人',
    phone VARCHAR(20) COMMENT '联系电话',
    status TINYINT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    del_flag TINYINT DEFAULT 0 COMMENT '删除标志',
    create_by VARCHAR(50) COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by VARCHAR(50) COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- -----------------------------------------------------------
-- 7. 待就业人员基本信息表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS unemployed_person;
CREATE TABLE unemployed_person (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '人员ID',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    sex TINYINT COMMENT '性别：1男 2女',
    id_card VARCHAR(18) COMMENT '身份证号',
    birth_date DATE COMMENT '出生日期',
    phone VARCHAR(20) COMMENT '联系电话',
    email VARCHAR(100) COMMENT '邮箱',
    address VARCHAR(300) COMMENT '家庭住址',
    highest_education VARCHAR(20) COMMENT '最高学历',
    graduate_school VARCHAR(100) COMMENT '毕业院校',
    major VARCHAR(100) COMMENT '专业',
    graduate_time DATE COMMENT '毕业时间',
    diploma_no VARCHAR(50) COMMENT '学历证书编号',
    skills TEXT COMMENT '专业技能',
    language_ability VARCHAR(200) COMMENT '语言能力',
    certificates VARCHAR(500) COMMENT '证书资质',
    expected_position VARCHAR(100) COMMENT '期望岗位',
    expected_salary VARCHAR(50) COMMENT '期望薪资',
    expected_city VARCHAR(100) COMMENT '期望工作地点',
    available_date DATE COMMENT '到岗时间',
    employment_status TINYINT DEFAULT 0 COMMENT '就业状态：0待就业 1已就业 2升学 3参军 4创业 5其他',
    photo VARCHAR(500) COMMENT '照片URL',
    resume_url VARCHAR(500) COMMENT '简历附件URL',
    del_flag TINYINT DEFAULT 0 COMMENT '删除标志',
    create_by VARCHAR(50) COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by VARCHAR(50) COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_name (name),
    INDEX idx_id_card (id_card),
    INDEX idx_phone (phone),
    INDEX idx_employment_status (employment_status),
    INDEX idx_major (major),
    INDEX idx_graduate_school (graduate_school)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='待就业人员基本信息表';

-- -----------------------------------------------------------
-- 8. 教育背景表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS education_background;
CREATE TABLE education_background (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    person_id BIGINT NOT NULL COMMENT '人员ID',
    school_name VARCHAR(100) COMMENT '学校名称',
    major VARCHAR(100) COMMENT '专业',
    education VARCHAR(20) COMMENT '学历',
    start_date DATE COMMENT '开始时间',
    end_date DATE COMMENT '结束时间',
    diploma_no VARCHAR(50) COMMENT '证书编号',
    del_flag TINYINT DEFAULT 0 COMMENT '删除标志',
    create_by VARCHAR(50) COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by VARCHAR(50) COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_person_id (person_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教育背景表';

-- -----------------------------------------------------------
-- 9. 工作经历表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS work_experience;
CREATE TABLE work_experience (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    person_id BIGINT NOT NULL COMMENT '人员ID',
    company_name VARCHAR(100) COMMENT '公司名称',
    position VARCHAR(100) COMMENT '职位',
    start_date DATE COMMENT '开始时间',
    end_date DATE COMMENT '结束时间',
    salary VARCHAR(50) COMMENT '薪资',
    leave_reason VARCHAR(200) COMMENT '离职原因',
    description TEXT COMMENT '工作描述',
    del_flag TINYINT DEFAULT 0 COMMENT '删除标志',
    create_by VARCHAR(50) COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by VARCHAR(50) COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_person_id (person_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工作经历表';

-- -----------------------------------------------------------
-- 10. 就业记录表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS employment_record;
CREATE TABLE employment_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    person_id BIGINT NOT NULL COMMENT '人员ID',
    company_name VARCHAR(100) COMMENT '就业单位',
    position VARCHAR(100) COMMENT '岗位名称',
    salary VARCHAR(50) COMMENT '薪资水平',
    entry_date DATE COMMENT '入职时间',
    contract_period VARCHAR(50) COMMENT '合同期限',
    employment_type TINYINT COMMENT '就业类型：1就业 2升学 3参军 4创业 5其他',
    status TINYINT DEFAULT 1 COMMENT '状态：1在职 2离职',
    del_flag TINYINT DEFAULT 0 COMMENT '删除标志',
    create_by VARCHAR(50) COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by VARCHAR(50) COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_person_id (person_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='就业记录表';

-- -----------------------------------------------------------
-- 11. 跟踪记录表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS follow_up_record;
CREATE TABLE follow_up_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    person_id BIGINT NOT NULL COMMENT '人员ID',
    follow_type TINYINT COMMENT '跟踪类型：1就业指导 2回访 3帮扶措施',
    content TEXT COMMENT '跟踪内容',
    follow_date DATE COMMENT '跟踪日期',
    next_follow_date DATE COMMENT '下次跟踪日期',
    result VARCHAR(500) COMMENT '跟踪结果',
    del_flag TINYINT DEFAULT 0 COMMENT '删除标志',
    create_by VARCHAR(50) COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by VARCHAR(50) COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_person_id (person_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='跟踪记录表';

-- -----------------------------------------------------------
-- 12. 岗位信息表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS job_post;
CREATE TABLE job_post (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '岗位ID',
    company_name VARCHAR(100) NOT NULL COMMENT '企业名称',
    job_name VARCHAR(100) NOT NULL COMMENT '岗位名称',
    recruit_num INT COMMENT '招聘人数',
    salary_min DECIMAL(10,2) COMMENT '薪资下限',
    salary_max DECIMAL(10,2) COMMENT '薪资上限',
    education_req VARCHAR(20) COMMENT '学历要求',
    experience_req VARCHAR(50) COMMENT '经验要求',
    job_description TEXT COMMENT '岗位描述',
    requirements TEXT COMMENT '任职要求',
    work_city VARCHAR(100) COMMENT '工作城市',
    industry VARCHAR(50) COMMENT '所属行业',
    contact_person VARCHAR(50) COMMENT '联系人',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    contact_email VARCHAR(100) COMMENT '联系邮箱',
    status TINYINT DEFAULT 1 COMMENT '状态：1招聘中 2已截止 3已招满',
    publish_date DATE COMMENT '发布日期',
    deadline DATE COMMENT '截止日期',
    del_flag TINYINT DEFAULT 0 COMMENT '删除标志',
    create_by VARCHAR(50) COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by VARCHAR(50) COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_job_name (job_name),
    INDEX idx_company_name (company_name),
    INDEX idx_work_city (work_city),
    INDEX idx_industry (industry),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='岗位信息表';

-- -----------------------------------------------------------
-- 13. 岗位推荐表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS job_recommendation;
CREATE TABLE job_recommendation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    person_id BIGINT NOT NULL COMMENT '人员ID',
    job_id BIGINT NOT NULL COMMENT '岗位ID',
    recommend_reason VARCHAR(500) COMMENT '推荐理由',
    status TINYINT DEFAULT 0 COMMENT '状态：0待处理 1已接受 2已拒绝 3已面试 4已录用',
    feedback VARCHAR(500) COMMENT '反馈信息',
    del_flag TINYINT DEFAULT 0 COMMENT '删除标志',
    create_by VARCHAR(50) COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by VARCHAR(50) COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_person_id (person_id),
    INDEX idx_job_id (job_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='岗位推荐表';

-- -----------------------------------------------------------
-- 14. 操作日志表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS sys_operation_log;
CREATE TABLE sys_operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    module VARCHAR(50) COMMENT '操作模块',
    type VARCHAR(20) COMMENT '操作类型',
    description VARCHAR(200) COMMENT '操作描述',
    method VARCHAR(200) COMMENT '请求方法',
    url VARCHAR(500) COMMENT '请求URL',
    ip VARCHAR(50) COMMENT '操作IP',
    request_param TEXT COMMENT '请求参数',
    response_result TEXT COMMENT '返回结果',
    status TINYINT COMMENT '操作状态：0失败 1成功',
    error_msg TEXT COMMENT '错误信息',
    operator VARCHAR(50) COMMENT '操作人',
    operate_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    cost_time BIGINT COMMENT '耗时（毫秒）'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- -----------------------------------------------------------
-- 15. 登录日志表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS sys_login_log;
CREATE TABLE sys_login_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    username VARCHAR(50) COMMENT '用户名',
    ip VARCHAR(50) COMMENT '登录IP',
    location VARCHAR(100) COMMENT '登录地点',
    browser VARCHAR(50) COMMENT '浏览器',
    os VARCHAR(50) COMMENT '操作系统',
    status TINYINT COMMENT '登录状态：0失败 1成功',
    msg VARCHAR(200) COMMENT '提示消息',
    login_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志表';

-- ============================================================
-- 初始数据
-- ============================================================

-- 初始化部门
INSERT INTO sys_dept (id, parent_id, dept_name, sort, leader) VALUES
(1, 0, '总部', 1, '管理员'),
(2, 1, '就业服务中心', 1, '张主任'),
(3, 1, '信息管理部', 2, '李主任'),
(4, 1, '培训指导部', 3, '王主任');

-- 初始化角色
INSERT INTO sys_role (id, role_name, role_key, sort, remark) VALUES
(1, '超级管理员', 'admin', 1, '拥有所有权限'),
(2, '就业指导员', 'counselor', 2, '负责就业指导和跟踪'),
(3, '信息录入员', 'operator', 3, '负责人员信息录入维护'),
(4, '查询员', 'viewer', 4, '仅查看权限');

-- 初始化管理员账号（密码：admin123）BCrypt加密
INSERT INTO sys_user (id, username, password, nickname, email, phone, sex, dept_id, status) VALUES
(1, 'admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '系统管理员', 'admin@example.com', '13800000000', 1, 1, 1),
(2, 'counselor', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '就业指导员', 'counselor@example.com', '13800000001', 1, 2, 1),
(3, 'operator', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '信息录入员', 'operator@example.com', '13800000002', 2, 3, 1);

-- 用户角色关联
INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1), (2, 2), (3, 3);

-- 初始化菜单
INSERT INTO sys_menu (id, menu_name, parent_id, sort, path, component, menu_type, perms, icon) VALUES
-- 一级菜单
(1, '系统管理', 0, 1, '/system', NULL, 'M', NULL, 'Setting'),
(2, '人员管理', 0, 2, '/person', NULL, 'M', NULL, 'User'),
(3, '就业跟踪', 0, 3, '/employment', NULL, 'M', NULL, 'Document'),
(4, '岗位管理', 0, 4, '/job', NULL, 'M', NULL, 'Briefcase'),
(5, '数据统计', 0, 5, '/statistics', NULL, 'M', NULL, 'DataAnalysis'),
-- 系统管理子菜单
(10, '用户管理', 1, 1, '/system/user', 'system/user/index', 'C', 'system:user:list', 'UserFilled'),
(11, '角色管理', 1, 2, '/system/role', 'system/role/index', 'C', 'system:role:list', 'Key'),
(12, '菜单管理', 1, 3, '/system/menu', 'system/menu/index', 'C', 'system:menu:list', 'Menu'),
(13, '部门管理', 1, 4, '/system/dept', 'system/dept/index', 'C', 'system:dept:list', 'OfficeBuilding'),
(14, '操作日志', 1, 5, '/system/log', 'system/log/index', 'C', 'system:log:list', 'Notebook'),
-- 人员管理子菜单
(20, '人员列表', 2, 1, '/person/list', 'person/list/index', 'C', 'person:list', 'List'),
(21, '人员录入', 2, 2, '/person/add', 'person/add/index', 'C', 'person:add', 'Plus'),
(22, '信息导入', 2, 3, '/person/import', 'person/import/index', 'C', 'person:import', 'Upload'),
-- 就业跟踪子菜单
(30, '就业记录', 3, 1, '/employment/record', 'employment/record/index', 'C', 'employment:record:list', 'Tickets'),
(31, '跟踪管理', 3, 2, '/employment/follow', 'employment/follow/index', 'C', 'employment:follow:list', 'Connection'),
-- 岗位管理子菜单
(40, '岗位列表', 4, 1, '/job/list', 'job/list/index', 'C', 'job:list', 'List'),
(41, '岗位推荐', 4, 2, '/job/recommend', 'job/recommend/index', 'C', 'job:recommend:list', 'Star'),
-- 数据统计子菜单
(50, '综合统计', 5, 1, '/statistics/overview', 'statistics/overview/index', 'C', 'statistics:overview', 'PieChart'),
(51, '就业分析', 5, 2, '/statistics/employment', 'statistics/employment/index', 'C', 'statistics:employment', 'TrendCharts');

-- 角色菜单关联（超级管理员拥有所有菜单权限）
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, id FROM sys_menu;

-- 就业指导员权限
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(2, 2), (2, 3), (2, 4), (2, 5),
(2, 20), (2, 21), (2, 30), (2, 31), (2, 40), (2, 41), (2, 50), (2, 51);

-- 信息录入员权限
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(3, 2), (3, 20), (3, 21), (3, 22);
