-- ============================================================
-- 舞宇 (Wuyu) Framework — 数据库迁移脚本
-- ============================================================
-- 用途：在已有数据库上升级表结构，不丢失数据
-- 用法：mysql -u root -p wuyu < wuyu-migration.sql
-- 兼容：MySQL 8.0+ / MariaDB 10.3+
-- 安全：所有 DDL 使用存储过程判断是否存在，可重复执行
-- ============================================================

USE `wuyu`;

-- ============================================================
-- 迁移 001: sys_config 添加 default_value 列
-- ============================================================
DROP PROCEDURE IF EXISTS `migrate_001`;

DELIMITER //
CREATE PROCEDURE `migrate_001`()
BEGIN
    DECLARE _cnt INT DEFAULT 0;
    SELECT COUNT(*) INTO _cnt FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_config' AND COLUMN_NAME = 'default_value';
    IF _cnt = 0 THEN
        ALTER TABLE `sys_config`
            ADD COLUMN `default_value` VARCHAR(500) DEFAULT NULL
            COMMENT '默认值（用于重置）' AFTER `config_value`;
    END IF;
END //
DELIMITER ;

CALL `migrate_001`();
DROP PROCEDURE `migrate_001`;

-- 填充已有配置的默认值（只有 NULL 时才更新）
UPDATE `sys_config` SET `default_value` = `config_value` WHERE `default_value` IS NULL;

-- ============================================================
-- 迁移 002: 创建用户导航设置表
-- ============================================================
CREATE TABLE IF NOT EXISTS `sys_user_setting` (
    `id`            BIGINT(20)   NOT NULL AUTO_INCREMENT  COMMENT 'ID',
    `user_id`       BIGINT(20)   NOT NULL                 COMMENT '用户ID',
    `setting_key`   VARCHAR(50)  NOT NULL                 COMMENT '设置键名',
    `setting_value` VARCHAR(255) NOT NULL                 COMMENT '设置值',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_setting` (`user_id`, `setting_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户导航设置表';

-- 为已有管理员导入默认导航设置（不存在才写入）
INSERT IGNORE INTO `sys_user_setting` (`user_id`, `setting_key`, `setting_value`) VALUES
(1, 'theme',          'light'),
(1, 'layoutSize',     'default'),
(1, 'fixedHeader',    'true'),
(1, 'showLogo',       'true'),
(1, 'showTagsView',   'true'),
(1, 'showBreadcrumb', 'true'),
(2, 'theme',          'light'),
(2, 'layoutSize',     'default'),
(2, 'fixedHeader',    'true'),
(2, 'showLogo',       'true'),
(2, 'showTagsView',   'true'),
(2, 'showBreadcrumb', 'true');

-- ============================================================
-- 迁移 003: 确保配置默认值与种子数据一致
-- ============================================================
UPDATE `sys_config` SET `default_value` = '舞宇开发框架' WHERE `config_key` = 'sys_name'          AND `default_value` IS NULL;
UPDATE `sys_config` SET `default_value` = '1.0.0'        WHERE `config_key` = 'sys_version'       AND `default_value` IS NULL;
UPDATE `sys_config` SET `default_value` = 'default'      WHERE `config_key` = 'sys_login_design'  AND `default_value` IS NULL;
UPDATE `sys_config` SET `default_value` = 'false'        WHERE `config_key` = 'sys_captcha'        AND `default_value` IS NULL;
UPDATE `sys_config` SET `default_value` = '123456'       WHERE `config_key` = 'sys_user_init_pwd' AND `default_value` IS NULL;
UPDATE `sys_config` SET `default_value` = 'true'         WHERE `config_key` = 'sys_data_panel'     AND `default_value` IS NULL;
UPDATE `sys_config` SET `default_value` = '#3b82f6'      WHERE `config_key` = 'sys_primary_color'  AND `default_value` IS NULL;
UPDATE `sys_config` SET `default_value` = '#10b981'      WHERE `config_key` = 'sys_success_color'  AND `default_value` IS NULL;
UPDATE `sys_config` SET `default_value` = '#f59e0b'      WHERE `config_key` = 'sys_warning_color'  AND `default_value` IS NULL;
UPDATE `sys_config` SET `default_value` = '#ef4444'      WHERE `config_key` = 'sys_danger_color'   AND `default_value` IS NULL;

-- ============================================================
-- 迁移 004: 系统监控 — 登录日志、操作日志、接口访问日志
-- ============================================================
CREATE TABLE IF NOT EXISTS `sys_login_log` (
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

CREATE TABLE IF NOT EXISTS `sys_operation_log` (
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

CREATE TABLE IF NOT EXISTS `sys_api_log` (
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

-- 系统监控菜单（使用 REPLACE INTO 幂等，新增菜单 ID 30-36）
REPLACE INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_type`, `path`, `component`, `icon`, `permission`, `order_num`, `visible`, `status`, `create_by`, `is_deleted`) VALUES
(30, 0,  '系统监控',   'M', '/monitor',             NULL,                                 'Monitor',    NULL,                   3, 1, 1, 'system', 0),
(31, 30, '登录日志',   'C', '/monitor/login-log',   'system/log/LoginLogView',           'UserFilled', 'system:log:list',    1, 1, 1, 'system', 0),
(32, 31, '清空日志',   'F', NULL,                   NULL,                                 NULL,         'system:login-log:delete',  1, 1, 1, 'system', 0),
(33, 30, '操作日志',   'C', '/monitor/operation-log','system/log/OperationLogView',       'Document',   'system:log:list',    2, 1, 1, 'system', 0),
(34, 33, '清空日志',   'F', NULL,                   NULL,                                 NULL,         'system:operation-log:delete',  1, 1, 1, 'system', 0),
(35, 30, '接口日志',   'C', '/monitor/api-log',      'system/log/ApiLogView',            'Connection', 'system:log:list',    3, 1, 1, 'system', 0),
(36, 35, '清空日志',   'F', NULL,                   NULL,                                 NULL,         'system:api-log:delete',  1, 1, 1, 'system', 0);

-- 为超级管理员分配监控菜单
REPLACE INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(1, 30), (1, 31), (1, 32), (1, 33), (1, 34), (1, 35), (1, 36);
