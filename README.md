# 待就业人员信息管理系统

> 基于 Spring Boot + Vue3 的就业服务平台，涵盖管理后台、企业端、求职者端三端架构。

## 项目简介

本系统是一个面向就业服务场景的综合管理平台，旨在为待就业人员、招聘企业和就业管理部门提供高效协作工具。系统支持人员信息管理、就业跟踪、岗位发布与推荐、简历投递、面试管理、数据统计分析等核心功能。

## 系统架构

```
┌─────────────────────────────────────────────────────────┐
│                      前端 (Vue 3)                        │
├──────────────┬──────────────────┬───────────────────────┤
│  管理后台     │    企业端         │     求职者端           │
│  /login      │  /company/login  │   /seeker/login       │
├──────────────┴──────────────────┴───────────────────────┤
│                  Axios + Vite Proxy                       │
├─────────────────────────────────────────────────────────┤
│              后端 (Spring Boot 3.2)                       │
├──────────────┬──────────────────┬───────────────────────┤
│  系统管理API  │   企业端API       │    求职者端API         │
├──────────────┴──────────────────┴───────────────────────┤
│  Spring Security + JWT │ MyBatis-Plus │ MySQL 8.0        │
└─────────────────────────────────────────────────────────┘
```

## 技术栈

### 后端
| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 3.2.5 | 基础框架 |
| Spring Security | 6.x | 安全认证 |
| MyBatis-Plus | 3.5.6 | ORM框架 |
| MySQL | 8.0+ | 数据库 |
| JWT (jjwt) | 0.12.5 | 无状态认证 |
| Knife4j | 4.4.0 | API文档 |
| Hutool | 5.8.26 | 工具库 |
| EasyExcel | 3.3.4 | Excel导入导出 |

### 前端
| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.4+ | 前端框架 |
| Vite | 5.x | 构建工具 |
| Element Plus | 2.5+ | UI组件库 |
| Pinia | 2.x | 状态管理 |
| Vue Router | 4.x | 路由管理 |
| Axios | 1.6+ | HTTP请求 |
| ECharts | 5.x | 数据可视化 |

## 功能模块

### 管理后台
- **系统管理**：用户管理、角色管理、部门管理、菜单管理、操作日志
- **人员管理**：待就业人员信息录入、查询、编辑、导入导出
- **就业跟踪**：就业记录登记、跟踪回访管理
- **岗位管理**：岗位信息维护、人岗推荐匹配
- **数据统计**：就业状态分析、学历分布、专业热度、月度趋势（ECharts可视化）
- **权限控制**：RBAC模型，不同角色看到不同菜单

### 企业端
- 企业注册（需管理员审核）与登录
- 发布/编辑/关闭招聘岗位
- 查看收到的求职申请
- 查看求职者简历详情
- 处理申请（邀请面试 / 不合适 / 录用）

### 求职者端
- 注册与登录
- 浏览岗位列表（支持关键词、城市、学历筛选）
- 查看岗位详情与企业信息
- 一键投递简历
- 查看投递记录与处理状态
- 接受/拒绝面试邀约
- 完善个人资料（自动创建人员档案）

## 项目结构

```
├── backend/                    # 后端 Spring Boot 项目
│   ├── src/main/java/com/employment/
│   │   ├── config/            # 配置类（Security、MyBatis-Plus）
│   │   ├── controller/        # 控制器
│   │   │   ├── company/       # 企业端接口
│   │   │   └── seeker/        # 求职者端接口
│   │   ├── entity/            # 实体类
│   │   ├── mapper/            # MyBatis Mapper
│   │   ├── service/           # 业务层
│   │   ├── security/          # JWT过滤器、认证相关
│   │   ├── util/              # 工具类
│   │   ├── dto/               # 数据传输对象
│   │   ├── vo/                # 返回值对象
│   │   └── exception/         # 全局异常处理
│   └── src/main/resources/
│       └── application.yml    # 应用配置
├── frontend/                   # 前端 Vue3 项目
│   ├── src/
│   │   ├── api/               # API接口定义
│   │   ├── assets/            # 静态资源
│   │   ├── layout/            # 后台布局组件
│   │   ├── router/            # 路由配置
│   │   ├── stores/            # Pinia状态管理
│   │   ├── utils/             # 工具函数
│   │   └── views/             # 页面组件
│   │       ├── login/         # 管理后台登录
│   │       ├── system/        # 系统管理页面
│   │       ├── person/        # 人员管理页面
│   │       ├── employment/    # 就业跟踪页面
│   │       ├── job/           # 岗位管理页面
│   │       ├── statistics/    # 数据统计页面
│   │       ├── company/       # 企业端页面
│   │       └── seeker/        # 求职者端页面
│   ├── vite.config.js
│   └── package.json
└── database/                   # 数据库脚本
    ├── init.sql               # 初始化脚本（建库建表+初始数据）
    └── upgrade_v2.sql         # V2升级脚本（企业端+求职者端）
```

## 快速开始

### 环境要求
- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- Node.js 18+

### 1. 初始化数据库

```bash
mysql -u root -p < database/init.sql
mysql -u root -p < database/upgrade_v2.sql
```

### 2. 启动后端

```bash
cd backend
# 修改 src/main/resources/application.yml 中的数据库连接配置
mvn spring-boot:run
```

后端启动后访问：`http://localhost:8088/api/doc.html`（API文档）

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端启动后访问：`http://localhost:5173`

## 默认账号

| 端 | 地址 | 账号 | 密码 |
|----|------|------|------|
| 管理后台 | `/login` | admin | admin123 |
| 管理后台 | `/login` | counselor | admin123 |
| 管理后台 | `/login` | operator | admin123 |
| 企业端 | `/company/login` | tech_hr | admin123 |
| 企业端 | `/company/login` | future_hr | admin123 |
| 求职者端 | `/seeker/login` | seeker1 | admin123 |
| 求职者端 | `/seeker/login` | seeker2 | admin123 |

## 系统截图

> 登录页面采用左右分栏设计：左侧渐变背景品牌展示区，右侧白色登录表单面板。

## 角色权限

| 角色 | 标识 | 可见模块 |
|------|------|----------|
| 超级管理员 | admin | 全部 |
| 就业指导员 | counselor | 人员管理、就业跟踪、岗位管理、数据统计 |
| 信息录入员 | operator | 人员管理 |
| 企业用户 | company | 企业端功能 |
| 求职者 | seeker | 求职者端功能 |

## 数据库设计

系统包含 20 张数据表：

- 系统管理：sys_user、sys_role、sys_menu、sys_user_role、sys_role_menu、sys_dept、sys_operation_log、sys_login_log
- 人员管理：unemployed_person、education_background、work_experience
- 就业跟踪：employment_record、follow_up_record
- 岗位管理：job_post、job_recommendation
- 企业端：company、company_user
- 求职者端：person_account、job_application、interview_invite

## License

MIT
