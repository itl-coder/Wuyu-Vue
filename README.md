# 舞宇框架 (Wuyu Framework)

> 轻量级前后端分离 RBAC 开发基座  
> Spring Boot 3.3.7 + Spring Security 6.3 + Vue 3 + Element Plus  
> JDK 17 / MySQL 8.0 / Redis 7

---

## 目录

- [1. 项目概述](#1-项目概述)
- [2. 技术栈](#2-技术栈)
- [3. 项目结构](#3-项目结构)
- [4. 快速启动](#4-快速启动)
- [5. 默认数据](#5-默认数据)
- [6. 数据库设计](#6-数据库设计)
- [7. 后端架构](#7-后端架构)
- [8. 前端架构](#8-前端架构)
- [9. API 接口清单](#9-api-接口清单)
- [10. 认证与权限](#10-认证与权限)
- [11. 动态菜单](#11-动态菜单)
- [12. 系统配置](#12-系统配置)
- [13. 登录页设计](#13-登录页设计)
- [14. 主题系统](#14-主题系统)
- [15. 部署说明](#15-部署说明)
- [16. 开发指南](#16-开发指南)

---

## 1. 项目概述

舞宇是一个面向企业级后台管理系统的开发框架，提供完整的 RBAC（基于角色的访问控制）能力：

| 功能 | 说明 |
|------|------|
| 用户管理 | 用户的增删改查、状态控制、角色分配 |
| 角色管理 | 角色维护、菜单权限分配、权限刷新 |
| 菜单管理 | 目录/菜单/按钮三级管理、树形展示 |
| 字典管理 | 系统字典类型和数据维护 |
| 系统配置 | 系统参数在线配置 |
| 登录认证 | JWT + Redis 双令牌架构 |
| 动态路由 | 基于角色权限的前端路由自动生成 |
| 按钮级权限 | v-permission 指令控制按钮显隐 |
| 多套登录设计 | 默认/玻璃/分割 三种风格一键切换 |
| 暗黑模式 | View Transition API 圆形扩散动画 |
| 数据维护 | 登录页一键初始化数据库/重置种子数据 |
| API 文档 | Knife4j 自动生成接口文档 |

### 设计理念

- **极简**: 最小化依赖，只引必需组件
- **清晰**: 模块分层明确，代码职责单一
- **现代**: JDK17、Vue3 Composition API、TypeScript、Vite

---

## 2. 技术栈

### 2.1 后端

| 技术 | 版本 | 说明 |
|------|------|------|
| JDK | 17 | 长期支持版本 |
| Spring Boot | 3.3.7 | 应用框架 |
| Spring Security | 6.3.6 | 安全认证 |
| Spring Data Redis | 3.3.7 | Redis 集成 |
| MyBatis-Plus | 3.5.7 | ORM + 分页 |
| MySQL | 8.0+ | 关系数据库 |
| Redis | 7.0+ | 缓存 / 会话管理 |
| JJWT | 0.9.1 | JWT 签发与校验 |
| Fastjson2 | 2.0.43 | JSON 序列化 |
| Lombok | 1.18.30 | 代码简化 |
| Knife4j | 4.5.0 | API 文档 |
| HikariCP | 5.1.0 | 数据库连接池 |

### 2.2 前端

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.4.21 | Composition API |
| Vite | 5.2.0 | 构建工具 |
| TypeScript | 5.4.2 | 类型安全 |
| Vue Router | 4.3.0 | 路由管理 |
| Pinia | 2.1.7 | 状态管理 |
| Axios | 1.6.7 | HTTP 客户端 |
| Element Plus | 2.6.1 | UI 组件库 |
| @element-plus/icons-vue | 2.3.1 | 图标库 |
| @vueuse/core | 10.9.0 | 组合式工具函数 |
| Sass | 1.71.1 | CSS 预处理器 |

---

## 3. 项目结构

```
wuyu/
├── pom.xml                          # 父 POM，统一版本管理
├── README.md                        # 本文档
├── doc/                             # 设计文档
│   ├── menu-design-spec.md          # 菜单管理页面设计规范
│   ├── theme-switch-animation.md    # 主题切换动画详解
│   └── dynamic-menu-implementation.md  # 动态菜单全链路
│
├── wuyu-common/                     # 【模块1】公共工具
│   └── src/main/java/com/wuyu/common/
│       ├── annotation/Log.java      #   @Log 操作日志注解
│       ├── base/
│       │   ├── BaseEntity.java      #   实体基类（通用字段）
│       │   └── LoginUser.java       #   Redis 缓存的用户主体
│       ├── config/                  #   通用配置
│       ├── exception/
│       │   ├── BusinessException.java   # 业务异常
│       │   └── ErrorCode.java       #   错误码枚举
│       ├── result/R.java            #   统一响应体 {code, msg, data}
│       └── utils/
│           └── SecurityUtils.java   #   获取当前登录用户
│
├── wuyu-framework/                  # 【模块2】框架基础设施
│   └── src/main/java/com/wuyu/framework/
│       ├── aspect/LogAspect.java    #   操作日志 AOP 切面
│       ├── config/
│       │   ├── SecurityConfig.java  #   Spring Security 配置
│       │   ├── RedisConfig.java     #   Redis 序列化配置
│       │   ├── Knife4jConfig.java   #   Knife4j API 文档配置
│       │   ├── MyBatisPlusConfig.java  # MyBatis-Plus 配置
│       │   ├── SpaConfig.java       #   SPA 路由回退配置
│       │   └── SysConfig.java       #   系统配置读取
│       ├── handler/
│       │   └── GlobalExceptionHandler.java  # 全局异常处理
│       ├── redis/
│       │   └── RedisCache.java      #   Redis 操作封装
│       └── security/
│           ├── JwtAuthenticationFilter.java    # JWT 校验过滤器
│           ├── JwtAuthenticationEntryPoint.java  # 401 未认证处理
│           ├── JwtAccessDeniedHandler.java     # 403 无权限处理
│           ├── TokenService.java    #   JWT 签发 / Redis 缓存
│           ├── UserDetailsLoader.java   #   用户加载接口
│           └── UserDetailsServiceImpl.java  # Security 认证桥接
│
├── wuyu-system/                     # 【模块3】业务系统
│   └── src/main/
│       ├── java/com/wuyu/system/
│       │   ├── controller/          #   控制器
│       │   │   ├── AuthController.java      # 认证 (登录/登出/路由)
│       │   │   ├── UserController.java      # 用户管理 CRUD
│       │   │   ├── RoleController.java      # 角色管理 + 权限分配
│       │   │   ├── MenuController.java      # 菜单树 CRUD
│       │   │   ├── DictController.java      # 字典管理
│       │   │   ├── ConfigController.java    # 系统配置
│       │   │   └── DatabaseInitController.java # 数据库初始化
│       │   ├── dto/                 #   数据传输对象
│       │   │   ├── LoginRequest.java / LoginResponse.java
│       │   │   ├── UserInfoResponse.java
│       │   │   └── MenuTreeNode.java    # 菜单树节点（前端路由用）
│       │   ├── entity/              #   数据库实体
│       │   │   ├── SysUser.java     #   用户 (继承 BaseEntity)
│       │   │   ├── SysRole.java     #   角色
│       │   │   ├── SysMenu.java     #   菜单 (含 children 树字段)
│       │   │   ├── SysUserRole.java #   用户-角色关联
│       │   │   ├── SysRoleMenu.java #   角色-菜单关联
│       │   │   ├── SysConfig.java   #   系统配置
│       │   │   └── SysDict.java     #   系统字典
│       │   ├── mapper/              #   MyBatis Mapper 接口
│       │   │   ├── SysUserMapper.java / .xml
│       │   │   ├── SysRoleMapper.java / .xml
│       │   │   ├── SysMenuMapper.java / .xml
│       │   │   ├── SysRoleMenuMapper.java / .xml
│       │   │   └── SysUserRoleMapper.java / .xml
│       │   └── service/             #   业务服务
│       │       ├── SysUserService.java    # 用户管理
│       │       ├── SysRoleService.java    # 角色 + 权限分配
│       │       ├── SysMenuService.java    # 菜单树构建 + 权限查询
│       │       └── impl/
│       │           └── UserDetailsLoaderImpl.java  # 认证时加载用户
│       └── resources/
│           ├── mapper/*.xml         #   MyBatis SQL XML
│           └── sql/
│               ├── wuyu-schema.sql  #   建表 DDL（7张表）
│               └── wuyu-seed.sql    #   种子数据（幂等可重复执行）
│
├── wuyu-admin/                      # 【模块4】启动模块
│   └── src/main/
│       ├── java/com/wuyu/
│       │   └── WuyuApplication.java # Spring Boot 启动类
│       └── resources/
│           ├── application.yml      #   主配置
│           ├── application-dev.yml  #   开发环境 (debug日志)
│           └── application-prod.yml #   生产环境 (warn日志)
│
└── wuyu-ui/                         # 【前端项目】Vue3 + TS + Vite
    ├── package.json                 #   依赖和脚本
    ├── vite.config.ts               #   Vite 配置 (代理 /api → 8080)
    ├── tsconfig.json
    ├── index.html
    ├── .env.development             #   开发环境变量
    ├── .env.production              #   生产环境变量
    └── src/
        ├── main.ts                  #   入口 (CSS 加载顺序控制)
        ├── App.vue                  #   根组件
        ├── api/                     #   HTTP API 封装
        │   ├── auth.ts              #     认证 (login/info/routers/logout)
        │   ├── user.ts              #     用户管理 CRUD
        │   ├── role.ts              #     角色管理 + 菜单分配
        │   ├── menu.ts              #     菜单树 CRUD
        │   ├── dict.ts              #     字典管理
        │   └── init.ts              #     数据库初始化
        ├── router/
        │   ├── index.ts             #     路由守卫 + 动态路由注入
        │   └── routes.ts            #     静态路由 (/login, /404)
        ├── stores/modules/
        │   ├── user.ts              #     Token / 用户 / 角色 / 权限
        │   ├── permission.ts        #     菜单树 / 动态路由生成
        │   └── app.ts               #     侧边栏 / 主题
        ├── composables/
        │   └── useThemeTransition.ts #    主题切换动画引擎
        ├── directive/
        │   ├── index.ts             #     全局指令注册
        │   └── permission.ts        #     v-permission 按钮级权限
        ├── components/
        │   ├── ThemeSwitch.vue      #     太阳/月亮主题切换按钮
        │   └── IconPicker.vue       #     图标选择器
        ├── layout/
        │   └── AdminLayout.vue      #     管理后台布局 (侧边栏+顶栏+内容)
        ├── views/
        │   ├── login/
        │   │   ├── LoginView.vue    #     登录主页面 (配置驱动)
        │   │   ├── DataPanel.vue    #     数据维护弹窗
        │   │   └── designs/
        │   │       ├── DesignDefault.vue  # 默认风格 (渐变紫+白卡片)
        │   │       ├── DesignGlass.vue    # 玻璃风格 (网格+半透明)
        │   │       └── DesignSplit.vue    # 分割风格 (左右分屏)
        │   ├── dashboard/
        │   │   └── DashboardView.vue      # 首页仪表盘
        │   ├── system/
        │   │   ├── user/                  # 用户管理页
        │   │   ├── role/                  # 角色管理页 + 菜单分配弹窗
        │   │   ├── menu/                  # 菜单管理页 (树形表格)
        │   │   ├── config/                # 系统配置页
        │   │   └── dict/                  # 字典管理页
        │   └── error/
        │       └── NotFoundView.vue
        ├── utils/
        │   ├── request.ts           #     Axios 封装 (请求/响应拦截)
        │   ├── auth.ts              #     Token localStorage 管理
        │   ├── permission.ts        #     hasPermission 工具函数
        │   ├── validate.ts          #     表单校验规则
        │   ├── tree.ts              #     树操作工具
        │   └── iconRegistry.ts      #     图标注册表 (75个图标)
        └── assets/styles/
            ├── variables.css        #     CSS Variables 亮色默认值
            ├── dark.css             #     CSS Variables 暗色覆盖
            ├── view-transition.css  #     View Transition 伪元素样式
            ├── transition.css       #     Vue 过渡动画
            └── reset.css            #     CSS Reset
```

### 3.1 Maven 模块依赖

```
wuyu-admin (启动入口)
  ├── wuyu-framework (安全/缓存/配置/AOP)
  │     └── wuyu-common (公共工具/异常/响应体)
  └── wuyu-system (业务逻辑)
        ├── wuyu-framework
        └── wuyu-common
```

---

## 4. 快速启动

### 4.1 环境要求

| 软件 | 最低版本 | 说明 |
|------|---------|------|
| JDK | 17 | `JAVA_HOME` 环境变量 |
| Maven | 3.8+ | 或使用 mvnw |
| MySQL | 8.0+ | 创建 `wuyu` 空数据库 |
| Redis | 7.0+ | 默认端口 6379，无密码 |
| Node.js | 18+ | 前端构建 |

### 4.2 后端启动

```bash
# 1. 确保 MySQL 和 Redis 运行中

# 2. 创建数据库
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS wuyu DEFAULT CHARACTER SET utf8mb4;"

# 3. 初始化表和数据（二选一）
#    方式A: 命令行导入
mysql -u root -p wuyu < wuyu-system/src/main/resources/sql/wuyu-schema.sql
mysql -u root -p wuyu < wuyu-system/src/main/resources/sql/wuyu-seed.sql

#    方式B: 启动后访问登录页 → 自动弹出数据维护面板 → 一键初始化

# 4. 修改数据库密码（如需要）
#    编辑 wuyu-admin/src/main/resources/application-dev.yml
#    修改 spring.datasource.username / password

# 5. 启动后端
cd wuyu
mvn clean install -DskipTests
cd wuyu-admin
mvn spring-boot:run

# 6. 验证
curl http://localhost:8080/api/init/status
# API 文档: http://localhost:8080/doc.html
```

### 4.3 前端启动

```bash
cd wuyu-ui

# 安装依赖
npm install

# 开发模式 (端口 5173，自动代理 /api → localhost:8080)
npm run dev

# 生产构建
npm run build
# 输出: dist/ 目录，部署到 Nginx 或其他静态服务器
```

### 4.4 登录

打开浏览器访问 `http://localhost:5173`：

| 账号 | 密码 | 角色 | 权限范围 |
|------|------|------|---------|
| `admin` | `admin123` | 超级管理员 | 全部菜单 + 全部按钮 |
| `user` | `admin123` | 普通用户 | 仅菜单查看，无按钮操作权限 |

---

## 5. 默认数据

### 5.1 用户

| id | username | password (BCrypt编码) | nickname | status | 关联角色 |
|----|----------|----------------------|----------|--------|---------|
| 1 | admin | `$2a$10$O9SXJ2...` (明文: admin123) | 超级管理员 | 1(启用) | admin (id=1) |
| 2 | user | `$2a$10$O9SXJ2...` (明文: admin123) | 普通用户 | 1(启用) | user (id=2) |

### 5.2 角色

| id | roleName | roleKey | roleSort | status | 说明 |
|----|----------|---------|----------|--------|------|
| 1 | 超级管理员 | admin | 1 | 1(启用) | 拥有所有菜单和按钮权限 |
| 2 | 普通用户 | user | 2 | 1(启用) | 仅查看菜单，无按钮权限 |

### 5.3 完整菜单树

```
├── 系统管理 (M, id=1, parentId=0, Setting 图标)
│   ├── 用户管理 (C, id=2, /system/user, system:user:list, UserFilled 图标)
│   │   ├── 新增用户 (F, id=3, system:user:add)
│   │   ├── 编辑用户 (F, id=4, system:user:edit)
│   │   ├── 删除用户 (F, id=5, system:user:delete)
│   │   └── 导出用户 (F, id=6, system:user:export)
│   ├── 角色管理 (C, id=7, /system/role, system:role:list, Avatar 图标)
│   │   ├── 新增角色 (F, id=8, system:role:add)
│   │   ├── 编辑角色 (F, id=9, system:role:edit)
│   │   └── 删除角色 (F, id=10, system:role:delete)
│   └── 菜单管理 (C, id=11, /system/menu, system:menu:list, Menu 图标)
│       ├── 新增菜单 (F, id=12, system:menu:add)
│       ├── 编辑菜单 (F, id=13, system:menu:edit)
│       └── 删除菜单 (F, id=14, system:menu:delete)
└── 系统工具 (M, id=20, parentId=0, Tools 图标)
    ├── 系统配置 (C, id=21, /tool/config, system:config:list, SetUp 图标)
    │   ├── 新增配置 (F, id=22, system:config:add)
    │   ├── 编辑配置 (F, id=23, system:config:edit)
    │   └── 删除配置 (F, id=24, system:config:delete)
    └── 字典管理 (C, id=25, /tool/dict, system:dict:list, Notebook 图标)
        ├── 新增字典 (F, id=26, system:dict:add)
        ├── 编辑字典 (F, id=27, system:dict:edit)
        └── 删除字典 (F, id=28, system:dict:delete)
```

### 5.4 系统配置默认值

| config_key | config_value | config_type | 说明 |
|------------|-------------|-------------|------|
| `sys_name` | `舞宇开发框架` | 0(文本) | 系统显示名称 |
| `sys_version` | `1.0.0` | 0(文本) | 当前版本号 |
| `sys_login_design` | `default` | 0(文本) | 登录页设计(default/glass/split) |
| `sys_captcha` | `false` | 1(布尔) | 登录验证码开关 |
| `sys_user_init_pwd` | `123456` | 0(文本) | 新建用户默认密码 |
| `sys_data_panel` | `true` | 1(布尔) | 登录页数据维护入口 |

### 5.5 字典数据

| 字典类型 (dict_type) | 条目 |
|---------------------|------|
| `sys_user_gender` | 男(value=0) / 女(value=1) / 未知(value=2) |
| `sys_user_status` | 启用(value=1) / 禁用(value=0) |
| `sys_login_design` | 默认风格(default) / 玻璃风格(glass) / 分割风格(split) |
| `sys_switch` | 开启(true) / 关闭(false) |
| `sys_data_action` | 重置种子数据 / 初始化数据库 / 清理全部数据 |

---

## 6. 数据库设计

### 6.1 ER 关系

```
sys_user ──N:M── sys_user_role ──N:M── sys_role
                                              │
                                         N:M  │
                                              │
sys_menu ─────N:M───── sys_role_menu ─────────┘

sys_config    (独立表，无外键)
sys_dict      (自引用表，parent_id 关联自身)
```

### 6.2 表清单

| 表 | 说明 | 关键字段 |
|----|------|---------|
| `sys_user` | 系统用户 | username(唯一), password(BCrypt), status |
| `sys_role` | 系统角色 | role_name, role_key(唯一), role_sort |
| `sys_user_role` | 用户-角色关联 | user_id + role_id (联合唯一索引) |
| `sys_menu` | 菜单/权限 | parent_id(0=根), menu_type(M/C/F), path, component, permission |
| `sys_role_menu` | 角色-菜单关联 | role_id + menu_id (联合唯一索引) |
| `sys_config` | 系统配置 | config_key(唯一), config_value, config_type |
| `sys_dict` | 系统字典 | parent_id(自引用), dict_type, dict_value, dict_sort |

### 6.3 公共字段 (BaseEntity)

所有业务表统一包含：

| 字段 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| `create_by` | VARCHAR(64) | NULL | 创建者用户名 |
| `create_time` | DATETIME | CURRENT_TIMESTAMP | 创建时间 |
| `update_by` | VARCHAR(64) | NULL | 最后更新者 |
| `update_time` | DATETIME | CURRENT_TIMESTAMP ON UPDATE | 更新时间 |
| `is_deleted` | TINYINT(1) | 0 | 逻辑删除 (0=正常, 1=已删除) |

### 6.4 菜单类型 (menu_type) 说明

| 类型 | 代码 | path | component | permission | 前端表现 |
|------|------|------|-----------|------------|---------|
| 目录 | M | `/system` | NULL | NULL | el-sub-menu 分组折叠 |
| 菜单 | C | `/system/user` | `system/user/UserListView` | `system:user:list` | el-menu-item 路由跳转 |
| 按钮 | F | NULL | NULL | `system:user:add` | v-permission 指令控制 |

---

## 7. 后端架构

### 7.1 统一响应体 `R<T>`

```json
// 成功响应
{ "code": 200, "msg": "操作成功", "data": { ... } }

// 业务异常
{ "code": 500, "msg": "用户名已存在", "data": null }

// 未授权
{ "code": 401, "msg": "请先登录", "data": null }

// 无权限
{ "code": 403, "msg": "权限不足", "data": null }
```

### 7.2 错误码枚举

| 错误码 | 说明 |
|--------|------|
| `USER_NOT_FOUND` | 用户不存在 |
| `USERNAME_EXISTS` | 用户名已存在 |
| `ROLE_NOT_FOUND` | 角色不存在 |
| `ROLE_KEY_EXISTS` | 角色标识已存在 |
| `ROLE_HAS_USERS` | 角色下有用户，无法删除 |
| `MENU_NOT_FOUND` | 菜单不存在 |
| `MENU_HAS_CHILDREN` | 存在子菜单，无法删除 |

### 7.3 操作日志

```java
// 注解用法
@Log(title = "用户管理", businessType = "INSERT")
public R<Void> add(@RequestBody SysUser user) { ... }

// LogAspect 自动记录:
//   操作人 (从 SecurityContextHolder 获取)
//   IP 地址 (从 HttpServletRequest 获取)
//   请求 URI + HTTP 方法
//   模块名称 + 操作类型 (INSERT/UPDATE/DELETE/LOGIN/EXPORT)
//   方法参数 (JSON)
//   执行耗时 (ms)
//   执行结果 (成功/失败 + 错误信息)
```

### 7.4 接口权限

```java
// Spring Security 方法级注解
@PreAuthorize("hasAuthority('system:user:list')")    // 查询权限
@PreAuthorize("hasAuthority('system:user:add')")     // 新增权限
@PreAuthorize("hasAuthority('system:user:edit')")    // 编辑权限
@PreAuthorize("hasAuthority('system:user:delete')")  // 删除权限

// SecurityConfig 公开路径 (permitAll)
//   /auth/login, /auth/logout
//   /init/database, /init/status
//   /doc.html, /favicon.ico, /error
//   /system/configs/key/{key}  (登录页读配置)
//   /system/dicts/type/{type}  (登录页读字典)
```

### 7.5 JWT + Redis 会话架构

```
┌─────────────────────────────────────────────────┐
│ JWT (发给前端，存在 localStorage)                 │
│ Header:  { "alg": "HS256" }                     │
│ Payload: { "userId": 1, "loginUserKey": "uuid" }│
│ Signature: HMAC-SHA256(header.payload, secret)   │
│ 过期: 24小时（与Redis TTL一致）                    │
└─────────────────────────────────────────────────┘
                      │
                      │ 每次请求附加在 Authorization Header
                      ▼
┌─────────────────────────────────────────────────┐
│ Redis (存储完整用户信息)                           │
│                                                 │
│ Key: login_tokens:<loginUserKey>                │
│ Value: LoginUser {                              │
│   userId: 1,                                    │
│   username: "admin",                            │
│   nickname: "超级管理员",                         │
│   roles: ["admin"],                             │
│   permissions: ["*", "system:user:list", ...],  │
│   loginUserKey: "uuid",                         │
│   expireTime: 1700000000000                     │
│ }                                               │
│ TTL: 86400s (24h，与JWT一致)                     │
│                                                 │
│ Key: login_users:<userId>                       │
│ Value: Set<loginUserKey> (一个用户可有多端会话)    │
│ TTL: 86400s                                     │
└─────────────────────────────────────────────────┘
```

**设计要点**:
- JWT 最小化：只存 userId + loginUserKey，不存角色/权限
- 完整 LoginUser 存在 Redis，方便即时失效
- 角色权限变更 → `deleteUserSessions(userId)` → 清除 Redis → 用户下次请求 401 → 重新登录

### 7.6 关键 Redis 操作

```java
// RedisCache.java 核心方法

// 登录时缓存用户
setLoginUser(LoginUser loginUser)
  → SET login_tokens:<key> <LoginUser JSON> EX <ttl>
  → SADD login_users:<userId> <loginUserKey>

// 每次请求获取用户
getLoginUser(String loginUserKey)
  → GET login_tokens:<key>
  → Fastjson2 反序列化为 LoginUser (使用 loginUserRedisTemplate)

// 权限变更时清除用户所有会话
deleteUserSessions(Long userId)
  → SMEMBERS login_users:<userId>
  → DEL login_tokens:<key1>, DEL login_tokens:<key2>, ...
  → DEL login_users:<userId>

// 单个登出
logout(String loginUserKey)
  → DEL login_tokens:<key>
  → SREM login_users:<userId> <key>
```

---

## 8. 前端架构

### 8.1 HTTP 请求链路

```
组件调用 API 函数
  → Axios 实例 (baseURL=/api, timeout=15000ms)
  → 请求拦截器: 附加 Authorization: Bearer <token>
  → 后端处理 → 响应
  → 响应拦截器:
      code=200 → 解包返回 data (组件直接拿到业务数据)
      code=401 → removeToken() → window.location='/login'
      其他    → ElMessage.error(msg) → Promise.reject
```

### 8.2 路由守卫

```
router.beforeEach(to, from, next)

  to.path === '/login' ?
    → 清空 hasLoadedRoutes → next() 放行

  to.path === '/404' ?
    → next() 放行

  !getToken() ?
    → next('/login?redirect=' + to.path) 跳转登录页

  首次加载 (!hasLoadedRoutes) ?
    → userStore.loadUserInfo()                // GET /api/auth/info
    → permissionStore.generateRoutes()        // GET /api/auth/routers → 构建路由
    → router.removeRoute('AdminLayout')
    → router.addRoute({ path: '/', children: [dashboard, ...dynamicRoutes] })
    → hasLoadedRoutes = true
    → next({ ...to, replace: true })          // 重试导航

  非首次 ?
    → next() 直接放行
```

### 8.3 状态管理 (Pinia)

```
userStore (Pinia)
  ├── token: string | null              ← localStorage 'wuyu-token'
  ├── user: UserInfo | null             ← /auth/info
  ├── roles: string[]                   ← ["admin"] 或 ["user"]
  ├── permissions: string[]             ← ["*", "system:user:list", ...]
  ├── login(data) → loginApi → setToken → loadUserInfo
  ├── loadUserInfo() → getUserInfo → 设置 user/roles/permissions
  ├── logout() → logoutApi → resetState → removeToken
  └── resetState() → 清空所有 + 清除 localStorage Token

permissionStore (Pinia)
  ├── menuTree: MenuTreeNode[]          ← /auth/routers
  ├── dynamicRoutes: RouteRecordRaw[]   ← buildRoutes(menuTree)
  ├── generateRoutes()
  │     → getRouters()
  │     → walk(tree) 递归遍历
  │     → 仅叶子节点(有component)创建路由
  │     → 匹配 import.meta.glob('@/views/**/*.vue') 懒加载组件
  │     → router.addRoute() 动态注入
  └── resetRoutes() → 清空 menuTree/dynamicRoutes

appStore (Pinia)
  ├── sidebarCollapsed: boolean
  ├── theme: 'light' | 'dark'
  ├── device: 'desktop' | 'mobile'
  ├── toggleSidebar()
  ├── toggleTheme(event?) → View Transition API 圆形扩散 / 降级渐隐
  └── setTheme(mode) → 直接设置，无动画
```

### 8.4 环境变量

```bash
# .env.development
VITE_API_BASE_URL=/api
VITE_APP_TITLE=舞宇开发框架

# .env.production
VITE_API_BASE_URL=/api
VITE_APP_TITLE=舞宇开发框架
```

### 8.5 Vite 开发代理

```typescript
// vite.config.ts 关键配置
server: {
  port: 5173,
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true,
    }
  }
}
```

---

## 9. API 接口清单

### 9.1 认证接口

| 方法 | 路径 | 鉴权 | 说明 |
|------|------|------|------|
| POST | `/api/auth/login` | 无 | 用户登录 → JWT Token |
| POST | `/api/auth/logout` | Token | 用户登出 → 清除 Redis 会话 |
| GET | `/api/auth/info` | Token | 获取用户 + 角色 + 权限 |
| GET | `/api/auth/routers` | Token | 获取动态路由菜单树 |

### 9.2 用户管理

| 方法 | 路径 | 权限 | 说明 |
|------|------|------|------|
| GET | `/api/system/users` | system:user:list | 用户列表 |
| GET | `/api/system/users/{id}` | system:user:list | 用户详情 |
| POST | `/api/system/users` | system:user:add | 新增用户 |
| PUT | `/api/system/users/{id}` | system:user:edit | 更新用户 |
| DELETE | `/api/system/users/{ids}` | system:user:delete | 批量删除用户 |

### 9.3 角色管理

| 方法 | 路径 | 权限 | 说明 |
|------|------|------|------|
| GET | `/api/system/roles` | system:role:list | 角色列表 |
| GET | `/api/system/roles/{id}` | system:role:list | 角色详情 |
| POST | `/api/system/roles` | system:role:add | 新增角色 |
| PUT | `/api/system/roles/{id}` | system:role:edit | 更新角色 |
| DELETE | `/api/system/roles/{ids}` | system:role:delete | 批量删除角色 |
| GET | `/api/system/roles/{id}/menus` | system:role:list | 角色已有菜单ID列表 |
| PUT | `/api/system/roles/{id}/menus` | system:role:edit | 分配角色菜单权限 |

### 9.4 菜单管理

| 方法 | 路径 | 权限 | 说明 |
|------|------|------|------|
| GET | `/api/system/menus` | system:menu:list | 菜单树(管理页，含M/C/F) |
| GET | `/api/system/menus/tree` | system:menu:list | 菜单树(角色分配选择器) |
| GET | `/api/system/menus/{id}` | system:menu:list | 菜单详情 |
| POST | `/api/system/menus` | system:menu:add | 新增菜单 |
| PUT | `/api/system/menus/{id}` | system:menu:edit | 更新菜单 |
| DELETE | `/api/system/menus/{id}` | system:menu:delete | 删除菜单(检查子菜单) |

### 9.5 字典管理

| 方法 | 路径 | 权限 | 说明 |
|------|------|------|------|
| GET | `/api/system/dicts/type/{type}` | 公开 | 按字典类型查数据列表 |
| GET | `/api/system/dicts/types` | system:dict:list | 字典类型树 |
| POST | `/api/system/dicts` | system:dict:add | 新增字典 |
| PUT | `/api/system/dicts/{id}` | system:dict:edit | 更新字典 |
| DELETE | `/api/system/dicts/{ids}` | system:dict:delete | 批量删除字典 |

### 9.6 系统配置

| 方法 | 路径 | 权限 | 说明 |
|------|------|------|------|
| GET | `/api/system/configs` | system:config:list | 配置列表 |
| GET | `/api/system/configs/key/{key}` | 公开 | 按key查配置值(登录页使用) |
| POST | `/api/system/configs` | system:config:add | 新增配置 |
| PUT | `/api/system/configs/{id}` | system:config:edit | 更新配置 |
| DELETE | `/api/system/configs/{ids}` | system:config:delete | 批量删除配置 |

### 9.7 数据库初始化

| 方法 | 路径 | 鉴权 | 说明 |
|------|------|------|------|
| POST | `/api/init/database` | 无 | 执行建表 + 种子数据导入 |
| GET | `/api/init/status` | 无 | 检查 sys_user 表是否存在 |

---

## 10. 认证与权限

### 10.1 登录流程

```
① 前端 login({ username: "admin", password: "admin123" })
② POST /api/auth/login
③ Spring Security AuthenticationManager.authenticate(token)
   → UserDetailsServiceImpl.loadUserByUsername("admin")
     → UserDetailsLoaderImpl.loadByUsername("admin"):
        ├─ SysUserMapper.selectByUsername("admin") → SysUser
        ├─ SysUserMapper.selectRoleKeysByUserId(1) → ["admin"]
        ├─ SysUserMapper.selectPermissionsByUserId(1) → 所有权限字符串
        ├─ hasAllMenus(1)? → 用户菜单数 >= 总菜单数 → true
        │   → permissions 追加 "*" / "*:*:*" 通配符
        └─ 返回 LoginUser(userId=1, username="admin", roles=[...], permissions=[...])
④ TokenService.createToken(loginUser)
   ├─ loginUserKey = UUID.randomUUID()
   ├─ RedisCache.setLoginUser(loginUser) → SET + EX + SADD
   ├─ JWT = Jwts.builder().setClaims({userId, loginUserKey}).signWith(secret)
   └─ 返回 JWT String
⑤ 返回 LoginResponse { token: "...", expiresIn: 86400 }
⑥ 前端: setToken(token) → loadUserInfo() → generateRoutes()
```

### 10.2 权限控制三层

```
第一层 — 路由守卫:
  无Token → 跳转登录
  generateRoutes() 仅生成用户有权限的路由
  → 用户看不到无权限的菜单页面

第二层 — 接口鉴权:
  @PreAuthorize("hasAuthority('system:user:delete')")
  → Spring Security 方法级拦截
  → 无权限返回 403

第三层 — 按钮级权限:
  <el-button v-permission="'system:user:add'">新增</el-button>
  → mounted 时检查 permissions.includes('system:user:add')
  → 无权限 → DOM.removeChild() 直接移除按钮元素
```

### 10.3 超级管理员通配符

```
通配符: * 或 *:*:*
授予条件: 用户拥有的菜单数量 >= 数据库中所有菜单数量

前端:
  hasPermission(['*'], 'any_string') → true
  v-permission: permissions 含 '*' → 跳过移除

后端:
  SecurityContext 的 GrantedAuthority 列表同时包含:
    [*, *:*:*, system:user:list, system:user:add, ...]
  @PreAuthorize 检查具体权限字符串时通过
```

### 10.4 权限刷新机制

```
触发时机: 管理员修改角色菜单 / 删除角色
执行流程:
  SysRoleService.assignMenus(roleId, menuIds)
    ① roleMenuMapper.deleteByRoleId(roleId)     → 删除旧关联
    ② roleMenuMapper.batchInsert(list)          → 插入新关联
    ③ userRoleMapper.selectList(roleId)         → 查持有该角色的用户
    ④ forEach: redisCache.deleteUserSessions(userId) → 清除Redis会话

效果:
  用户下次请求:
    → JWT 有效 → 解析出 loginUserKey
    → Redis GET login_tokens:<key>
    → null (被管理员清除)
    → 响应 401
  前端响应拦截器:
    → code=401 → removeToken() → window.location='/login'
  用户重新登录 → 重新从数据库加载权限 → 新权限生效
```

---

## 11. 动态菜单

完整实现详见 [doc/dynamic-menu-implementation.md](doc/dynamic-menu-implementation.md)。

### 核心链路

```
数据库 sys_menu (平铺列表, parent_id → 父节点)
  → SysMenuService.getUserMenuTree(userId)
    → SysMenuMapper.selectMenusByUserId(userId)
      → JOIN sys_role_menu + sys_user_role
    → 过滤: M(目录) + C(菜单)，排除 F(按钮) 和 visible=0
    → buildTree(menus) → 平铺 → 嵌套树，按 orderNum 排序
    → List<MenuTreeNode> (JSON)
  → GET /api/auth/routers (AuthController.getRouters())
  → permissionStore.generateRoutes()
    → walk(tree) 递归遍历:
        节点有 component → 创建 RouteRecordRaw
        节点无 component (M型目录) → 跳过，继续递归子节点
    → import.meta.glob('@/views/**/*.vue') 懒加载组件匹配
    → router.addRoute({ path: '/', children: [dashboard, ...dynamicRoutes] })
  → AdminLayout 侧边栏渲染 menuTree
```

### 路由扁平化设计

后端菜单是树结构（M→C→F），但前端 Vue Router 使用平级路由：

- M 型目录仅用于侧边栏视觉分组（el-sub-menu）
- 不创建无 component 的嵌套路由（避免 router-view 渲染断裂）
- 所有 C 型菜单以绝对路径（如 `/system/user`）直接作为 AdminLayout 的子路由

---

## 12. 系统配置

### 12.1 配置键命名规范

使用 `snake_case` 下划线命名，前缀 `sys_` 表示系统内置配置。

### 12.2 配置类型

| config_type | 含义 | 前端组件 |
|-------------|------|---------|
| 0 | 文本 | el-input |
| 1 | 布尔 | el-switch (true/false 字符串) |
| 2 | 数字 | el-input-number |
| 3 | JSON | el-input (textarea) |

### 12.3 读取方式

```java
// 后端: 注入 SysConfig 后调用
@Autowired
private SysConfig sysConfig;
String name = sysConfig.getByKey("sys_name");        // → "舞宇开发框架"
boolean captcha = sysConfig.getBoolByKey("sys_captcha", false);
```

```typescript
// 前端: HTTP 请求
import request from '@/utils/request'
const value = await request.get('/system/configs/key/sys_name')
```

---

## 13. 登录页设计

### 13.1 三套设计

| config_value | 组件文件 | 视觉特点 |
|-------------|---------|---------|
| `default` | `designs/DesignDefault.vue` | 渐变紫色背景 + 白色毛玻璃卡片 + 三个浮动光球动画 |
| `glass` | `designs/DesignGlass.vue` | 深蓝网格背景 + 半透明玻璃态卡片 + 渐变色头像圆 |
| `split` | `designs/DesignSplit.vue` | 左右分屏: 深色品牌区(特性列表) + 浅色表单区 |

### 13.2 组件接口约定

每个设计组件遵循统一接口：

```vue
<script setup lang="ts">
defineProps<{ loading: boolean }>()
const emit = defineEmits<{ login: [data: { username: string; password: string }] }>()

// 使用 el-form + rules 验证
const formRef = ref()
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}
async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  emit('login', { username, password })
}
</script>
```

### 13.3 数据维护面板

登录页 `onMounted` 时自动检测：
1. 调用 `GET /api/init/status` 检查数据库是否已初始化
2. 读取 `sys_data_panel` 配置（`GET /api/system/configs/key/sys_data_panel`）
3. 配置为 `true` 且未初始化 → 自动弹出数据维护面板
4. 面板提供三种操作：重置种子数据 / 初始化数据库 / 清理全部数据

---

## 14. 主题系统

完整实现详见 [doc/theme-switch-animation.md](doc/theme-switch-animation.md)。

### 14.1 七层架构

```
第1层: CSS Variables (variables.css / dark.css)
  :root { --color-bg-base: #fff; }
  [data-theme='dark'] { --color-bg-base: #0f172a; }

第2层: View Transition API (Chrome 111+)
  document.startViewTransition(callback)
  → 旧快照 + 新快照 + clip-path 圆形扩散动画 (500ms, 60fps)

第3层: 降级方案 (Firefox / Safari)
  html.theme-transiting * { transition: background-color 0.35s ... }

第4层: useThemeTransition.ts (纯函数 composable)
  toggleTheme(event) → 选择动画引擎 → applyDOM → localStorage 持久化

第5层: ThemeSwitch.vue (UI 按钮)
  太阳/月亮 图标旋转切换 + 点击坐标传递给动画引擎

第6层: appStore (Pinia 状态)
  theme: ref<'light'|'dark'> + setTheme() + toggleTheme()

第7层: main.ts (CSS 加载顺序)
  reset.css → variables.css → dark.css → view-transition.css → transition.css
```

### 14.2 关键颜色变量

| Token | 亮色 | 暗色 | 用途 |
|-------|------|------|------|
| `--color-bg-base` | `#ffffff` | `#0f172a` | 页面底色 |
| `--color-bg-elevated` | `#ffffff` | `#1e293b` | 卡片/弹窗 |
| `--color-bg-subtle` | `#f8fafc` | `#1e293b` | 表头/悬停 |
| `--color-bg-muted` | `#f1f5f9` | `#334155` | 禁用态 |
| `--color-border-light` | `#e2e8f0` | `#334155` | 分割线 |
| `--color-border` | `#cbd5e1` | `#475569` | 输入框边框 |
| `--color-text-primary` | `#0f172a` | `#f1f5f9` | 标题/正文 |
| `--color-text-secondary` | `#475569` | `#94a3b8` | 辅助文字 |
| `--color-text-tertiary` | `#94a3b8` | `#64748b` | 占位符/禁用文字 |

---

## 15. 部署说明

### 15.1 后端打包

```bash
mvn clean package -DskipTests
# 输出: wuyu-admin/target/wuyu-admin-1.0.0-SNAPSHOT.jar

# 开发环境启动
java -jar wuyu-admin-1.0.0-SNAPSHOT.jar --spring.profiles.active=dev

# 生产环境启动
java -jar wuyu-admin-1.0.0-SNAPSHOT.jar --spring.profiles.active=prod
```

### 15.2 前端打包

```bash
npm run build
# 输出: dist/ 目录

# 预览
npm run preview
```

### 15.3 Nginx 部署示例

```nginx
server {
    listen 80;
    server_name wuyu.example.com;

    # 前端静态资源
    location / {
        root /app/wuyu-ui/dist;
        index index.html;
        try_files $uri $uri/ /index.html;  # Vue Router History 模式
    }

    # 后端 API 代理
    location /api/ {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

---

## 16. 开发指南

### 16.1 添加新业务模块

**后端步骤**:
1. 在 `wuyu-seed.sql` 添加菜单数据（M 目录 → C 菜单 → F 按钮）
2. 在 `wuyu-seed.sql` 添加 admin 角色的关联数据
3. 创建 Entity (继承 BaseEntity) → Mapper 接口 + XML → Service → Controller
4. 在 Controller 方法上添加 `@PreAuthorize` 注解

**前端步骤**:
1. 在 `types/` 中定义 TypeScript 接口
2. 在 `api/` 中封装 HTTP 请求函数
3. 在 `views/` 中创建 Vue 页面组件
4. 组件路径需与后端菜单 `component` 字段一致（如 `system/user/UserListView`）
5. 按钮添加 `v-permission="'system:xxx:add'"` 指令
6. `import.meta.glob` 自动扫描 `views/**/*.vue`，无需手动注册路由

### 16.2 添加登录页设计

1. 在 `views/login/designs/` 创建 `DesignXxx.vue`
2. Props: `loading: boolean`，Emits: `login: [data]`
3. 在 `LoginView.vue` 的 `designMap` 中添加映射
4. 在 `sys_login_design` 字典添加条目
5. 修改 `sys_login_design` 系统配置即可切换

### 16.3 种子数据

`wuyu-seed.sql` 使用 `REPLACE INTO`（非 `INSERT INTO`）：
- 主键/唯一键存在时 → DELETE + INSERT（数据刷新）
- 不存在时 → INSERT（新数据）
- 可安全地多次执行，不会报主键冲突

```sql
REPLACE INTO `sys_user` (`id`, `username`, ...) VALUES (1, 'admin', ...);
```

### 16.4 常用命令

```bash
# === 后端 ===
mvn clean install -DskipTests       # 编译全部模块
mvn spring-boot:run                 # 启动后端 (在 wuyu-admin 目录)
mvn test                            # 运行测试

# === 前端 ===
npm run dev                         # 开发模式 (localhost:5173)
npm run build                       # 生产构建
npm run lint                        # ESLint 检查
npm run format                      # Prettier 格式化

# === 数据库 ===
# 重置为初始状态
mysql -u root -p wuyu < wuyu-system/src/main/resources/sql/wuyu-schema.sql
mysql -u root -p wuyu < wuyu-system/src/main/resources/sql/wuyu-seed.sql

# 或通过登录页 → 数据维护面板 → "重置种子数据"

# === API 文档 ===
# 启动后端后访问: http://localhost:8080/doc.html
```

### 16.5 文档索引

| 文档 | 内容 |
|------|------|
| [doc/menu-design-spec.md](doc/menu-design-spec.md) | 菜单管理页面 UI 规范、树形表格、双主题色板、表单弹窗 |
| [doc/theme-switch-animation.md](doc/theme-switch-animation.md) | View Transition API 动画引擎、7层架构、降级兼容方案 |
| [doc/dynamic-menu-implementation.md](doc/dynamic-menu-implementation.md) | 动态菜单全链路（数据库SQL→后端认证→前端路由→侧边栏渲染） |

---

## License

MIT
