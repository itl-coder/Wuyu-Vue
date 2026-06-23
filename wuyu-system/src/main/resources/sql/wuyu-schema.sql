-- ============================================================
-- 舞宇 (Wuyu) Framework — 数据库初始化脚本
-- 版本: 1.0.0
-- 数据库: MySQL 8.0+
-- 字符集: utf8mb4 (支持emoji和特殊字符)
-- ============================================================

CREATE DATABASE IF NOT EXISTS `wuyu` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `wuyu`;

-- ============================================================
-- 1. sys_user — 系统用户表
-- ============================================================
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
    `id`             BIGINT(20)   NOT NULL AUTO_INCREMENT  COMMENT '用户ID',
    `username`       VARCHAR(64)  NOT NULL                 COMMENT '登录用户名（唯一）',
    `password`       VARCHAR(128) NOT NULL                 COMMENT 'BCrypt加密密码',
    `nickname`       VARCHAR(64)  NOT NULL                 COMMENT '显示昵称',
    `email`          VARCHAR(128) DEFAULT NULL             COMMENT '邮箱',
    `phone`          VARCHAR(20)  DEFAULT NULL             COMMENT '手机号',
    `avatar`         VARCHAR(255) DEFAULT NULL             COMMENT '头像URL',
    `status`         TINYINT(1)   NOT NULL DEFAULT 1       COMMENT '状态：0=禁用, 1=启用',
    `gender`         TINYINT(1)   DEFAULT NULL             COMMENT '性别：0=男, 1=女, 2=未知',
    `remark`         VARCHAR(500) DEFAULT NULL             COMMENT '备注',
    `last_login_ip`  VARCHAR(45)  DEFAULT NULL             COMMENT '最后登录IP',
    `last_login_at`  DATETIME     DEFAULT NULL             COMMENT '最后登录时间',
    `create_by`      VARCHAR(64)  DEFAULT NULL             COMMENT '创建者',
    `create_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by`      VARCHAR(64)  DEFAULT NULL             COMMENT '更新者',
    `update_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted`     TINYINT(1)   NOT NULL DEFAULT 0       COMMENT '逻辑删除：0=未删除, 1=已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`, `is_deleted`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';

-- ============================================================
-- 2. sys_role — 系统角色表
-- ============================================================
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
    `id`          BIGINT(20)   NOT NULL AUTO_INCREMENT  COMMENT '角色ID',
    `role_name`   VARCHAR(64)  NOT NULL                 COMMENT '角色显示名称',
    `role_key`    VARCHAR(64)  NOT NULL                 COMMENT '角色标识（如 admin, user）',
    `role_sort`   INT(4)       NOT NULL DEFAULT 0       COMMENT '显示排序',
    `status`      TINYINT(1)   NOT NULL DEFAULT 1       COMMENT '状态：0=禁用, 1=启用',
    `remark`      VARCHAR(500) DEFAULT NULL             COMMENT '备注',
    `create_by`   VARCHAR(64)  DEFAULT NULL             COMMENT '创建者',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_by`   VARCHAR(64)  DEFAULT NULL             COMMENT '更新者',
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `is_deleted`  TINYINT(1)   NOT NULL DEFAULT 0       COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_key` (`role_key`, `is_deleted`),
    KEY `idx_role_sort` (`role_sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统角色表';

-- ============================================================
-- 3. sys_user_role — 用户-角色关联表
-- ============================================================
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
    `id`      BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT(20) NOT NULL                COMMENT '用户ID',
    `role_id` BIGINT(20) NOT NULL                COMMENT '角色ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
    KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户-角色关联表';

-- ============================================================
-- 4. sys_menu — 系统菜单/权限表
-- ============================================================
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu` (
    `id`          BIGINT(20)   NOT NULL AUTO_INCREMENT  COMMENT '菜单ID',
    `parent_id`   BIGINT(20)   NOT NULL DEFAULT 0       COMMENT '父菜单ID（0=根节点）',
    `menu_name`   VARCHAR(64)  NOT NULL                 COMMENT '菜单名称',
    `menu_type`   CHAR(1)      NOT NULL                 COMMENT '菜单类型：M=目录, C=菜单, F=按钮',
    `path`        VARCHAR(255) DEFAULT NULL             COMMENT '路由路径（如 /system/user）',
    `component`   VARCHAR(255) DEFAULT NULL             COMMENT '组件路径（如 system/user/UserListView）',
    `icon`        VARCHAR(100) DEFAULT NULL             COMMENT '图标名称',
    `permission`  VARCHAR(200) DEFAULT NULL             COMMENT '权限字符串（如 system:user:list）',
    `order_num`   INT(4)       NOT NULL DEFAULT 0       COMMENT '显示排序',
    `visible`     TINYINT(1)   NOT NULL DEFAULT 1       COMMENT '是否可见：0=隐藏, 1=可见',
    `status`      TINYINT(1)   NOT NULL DEFAULT 1       COMMENT '状态：0=禁用, 1=启用',
    `remark`      VARCHAR(500) DEFAULT NULL             COMMENT '备注',
    `create_by`   VARCHAR(64)  DEFAULT NULL             COMMENT '创建者',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_by`   VARCHAR(64)  DEFAULT NULL             COMMENT '更新者',
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `is_deleted`  TINYINT(1)   NOT NULL DEFAULT 0       COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_order_num` (`order_num`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统菜单/权限表';

-- ============================================================
-- 5. sys_role_menu — 角色-菜单关联表
-- ============================================================
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu` (
    `id`      BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `role_id` BIGINT(20) NOT NULL                COMMENT '角色ID',
    `menu_id` BIGINT(20) NOT NULL                COMMENT '菜单ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_menu` (`role_id`, `menu_id`),
    KEY `idx_menu_id` (`menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色-菜单关联表';

-- ============================================================
-- 6. sys_config — 系统配置表
-- ============================================================
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config` (
    `id`            BIGINT(20)   NOT NULL AUTO_INCREMENT  COMMENT '配置ID',
    `config_name`   VARCHAR(100) NOT NULL                 COMMENT '配置名称',
    `config_key`    VARCHAR(100) NOT NULL                 COMMENT '配置键名（唯一）',
    `config_value`  VARCHAR(500) NOT NULL                 COMMENT '配置值',
    `default_value` VARCHAR(500) DEFAULT NULL             COMMENT '默认值（用于重置）',
    `config_type`   TINYINT(1)   NOT NULL DEFAULT 0       COMMENT '类型：0=文本, 1=布尔, 2=数字, 3=JSON',
    `remark`        VARCHAR(500) DEFAULT NULL             COMMENT '备注',
    `create_by`     VARCHAR(64)  DEFAULT NULL             COMMENT '创建者',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_by`     VARCHAR(64)  DEFAULT NULL             COMMENT '更新者',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `is_deleted`    TINYINT(1)   NOT NULL DEFAULT 0       COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_key` (`config_key`, `is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';

-- ============================================================
-- 7. sys_dict — 系统字典表
-- ============================================================
DROP TABLE IF EXISTS `sys_dict`;
CREATE TABLE `sys_dict` (
    `id`          BIGINT(20)   NOT NULL AUTO_INCREMENT  COMMENT '字典ID',
    `parent_id`   BIGINT(20)   NOT NULL DEFAULT 0       COMMENT '父ID：0=字典类型, 非0=字典数据',
    `dict_name`   VARCHAR(100) NOT NULL                 COMMENT '字典标签',
    `dict_type`   VARCHAR(100) DEFAULT NULL             COMMENT '字典类型Key（仅类型节点有值）',
    `dict_value`  VARCHAR(100) DEFAULT NULL             COMMENT '字典值（仅数据节点有值）',
    `dict_sort`   INT(4)       NOT NULL DEFAULT 0       COMMENT '排序',
    `css_class`   VARCHAR(100) DEFAULT NULL             COMMENT 'CSS样式类（如 el-tag--success）',
    `status`      TINYINT(1)   NOT NULL DEFAULT 1       COMMENT '状态：0=禁用, 1=启用',
    `remark`      VARCHAR(500) DEFAULT NULL             COMMENT '备注',
    `create_by`   VARCHAR(64)  DEFAULT NULL             COMMENT '创建者',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_by`   VARCHAR(64)  DEFAULT NULL             COMMENT '更新者',
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `is_deleted`  TINYINT(1)   NOT NULL DEFAULT 0       COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_dict_type` (`dict_type`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_dict_sort` (`dict_sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统字典表';

-- ============================================================
-- 8. sys_user_setting — 用户导航设置表
-- ============================================================
DROP TABLE IF EXISTS `sys_user_setting`;
CREATE TABLE `sys_user_setting` (
    `id`            BIGINT(20)   NOT NULL AUTO_INCREMENT  COMMENT 'ID',
    `user_id`       BIGINT(20)   NOT NULL                 COMMENT '用户ID',
    `setting_key`   VARCHAR(50)  NOT NULL                 COMMENT '设置键名',
    `setting_value` VARCHAR(255) NOT NULL                 COMMENT '设置值',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_setting` (`user_id`, `setting_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户导航设置表';

-- ============================================================
-- 9. sys_ui_theme — UI 主题配置表
-- ============================================================
DROP TABLE IF EXISTS `sys_ui_theme`;
CREATE TABLE `sys_ui_theme` (
    `id`           BIGINT(20)   NOT NULL AUTO_INCREMENT  COMMENT 'ID',
    `design_key`   VARCHAR(50)  NOT NULL                 COMMENT '关联登录页设计Key（如 default/cyber）',
    `border_radius` VARCHAR(20) NOT NULL DEFAULT 'rounded' COMMENT '圆角风格: sharp/rounded/pill',
    `font_family`  VARCHAR(30)  NOT NULL DEFAULT 'sans'  COMMENT '字体风格: sans/serif/mono',
    `shadow_style` VARCHAR(20)  NOT NULL DEFAULT 'subtle' COMMENT '阴影风格: flat/subtle/elevated',
    `input_style`  VARCHAR(20)  NOT NULL DEFAULT 'outline' COMMENT '输入框风格: outline/filled/underline',
    `is_system`    TINYINT(1)   NOT NULL DEFAULT 1       COMMENT '系统内置: 1=内置 0=用户自定义',
    `create_by`    VARCHAR(64)  DEFAULT NULL             COMMENT '创建者',
    `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_by`    VARCHAR(64)  DEFAULT NULL             COMMENT '更新者',
    `update_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_design_key` (`design_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='UI主题配置表';

-- ============================================================
-- 10. sys_login_log — 登录日志表
-- ============================================================
DROP TABLE IF EXISTS `sys_login_log`;
CREATE TABLE `sys_login_log` (
    `id`           BIGINT(20)   NOT NULL AUTO_INCREMENT  COMMENT '日志ID',
    `username`     VARCHAR(64)  NOT NULL                 COMMENT '登录用户名',
    `ip_address`   VARCHAR(45)  DEFAULT NULL             COMMENT 'IP地址',
    `user_agent`   VARCHAR(500) DEFAULT NULL             COMMENT '浏览器User-Agent',
    `status`       TINYINT(1)   NOT NULL DEFAULT 1       COMMENT '状态：0=失败, 1=成功',
    `message`      VARCHAR(500) DEFAULT NULL             COMMENT '提示信息',
    `login_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
    PRIMARY KEY (`id`),
    KEY `idx_username` (`username`),
    KEY `idx_login_time` (`login_time`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='登录日志表';

-- ============================================================
-- 11. sys_operation_log — 操作日志表
-- ============================================================
DROP TABLE IF EXISTS `sys_operation_log`;
CREATE TABLE `sys_operation_log` (
    `id`             BIGINT(20)   NOT NULL AUTO_INCREMENT  COMMENT '日志ID',
    `operator`       VARCHAR(64)  DEFAULT NULL             COMMENT '操作人',
    `module`         VARCHAR(100) DEFAULT NULL             COMMENT '操作模块',
    `business_type`  VARCHAR(50)  DEFAULT NULL             COMMENT '业务类型：INSERT/UPDATE/DELETE/EXPORT/OTHER',
    `request_method` VARCHAR(10)  DEFAULT NULL             COMMENT '请求方法：GET/POST/PUT/DELETE',
    `request_url`    VARCHAR(255) DEFAULT NULL             COMMENT '请求URL',
    `request_params` TEXT         DEFAULT NULL             COMMENT '请求参数（JSON）',
    `response_result` TEXT        DEFAULT NULL             COMMENT '响应结果（JSON，截断）',
    `ip_address`     VARCHAR(45)  DEFAULT NULL             COMMENT 'IP地址',
    `status`         TINYINT(1)   NOT NULL DEFAULT 1       COMMENT '状态：0=失败, 1=成功',
    `error_msg`      VARCHAR(2000) DEFAULT NULL            COMMENT '错误信息',
    `elapsed`        INT(11)      DEFAULT 0                COMMENT '执行耗时（毫秒）',
    `operation_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (`id`),
    KEY `idx_operator` (`operator`),
    KEY `idx_module` (`module`),
    KEY `idx_status` (`status`),
    KEY `idx_operation_time` (`operation_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- ============================================================
-- 12. sys_api_log — 接口访问日志表
-- ============================================================
DROP TABLE IF EXISTS `sys_api_log`;
CREATE TABLE `sys_api_log` (
    `id`             BIGINT(20)   NOT NULL AUTO_INCREMENT  COMMENT '日志ID',
    `request_method` VARCHAR(10)  NOT NULL                 COMMENT '请求方法',
    `request_url`    VARCHAR(255) NOT NULL                 COMMENT '请求URL',
    `request_params` TEXT         DEFAULT NULL             COMMENT '请求参数',
    `ip_address`     VARCHAR(45)  DEFAULT NULL             COMMENT 'IP地址',
    `response_code`  INT(11)      DEFAULT NULL             COMMENT 'HTTP响应码',
    `elapsed`        INT(11)      DEFAULT 0                COMMENT '执行耗时（毫秒）',
    `operator`       VARCHAR(64)  DEFAULT NULL             COMMENT '操作人（已认证则为用户名）',
    `user_agent`     VARCHAR(500) DEFAULT NULL             COMMENT '浏览器User-Agent',
    `access_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '访问时间',
    PRIMARY KEY (`id`),
    KEY `idx_request_url` (`request_url`),
    KEY `idx_response_code` (`response_code`),
    KEY `idx_operator` (`operator`),
    KEY `idx_access_time` (`access_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='接口访问日志表';
