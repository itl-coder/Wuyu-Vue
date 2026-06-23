-- ============================================================
-- 舞宇 (Wuyu) Framework — 种子数据（幂等：可重复执行）
-- ============================================================
-- 使用 REPLACE INTO 而非 INSERT INTO：
-- - 主键/唯一键存在时 → DELETE + INSERT（数据刷新）
-- - 主键/唯一键不存在时 → INSERT（新数据）
-- 因此本脚本可安全地多次执行，不会报主键冲突

USE `wuyu`;

-- ============================================================
-- 管理员用户 (密码: admin123, BCrypt编码)
-- ============================================================
REPLACE INTO `sys_user` (`id`, `username`, `password`, `nickname`, `status`, `remark`, `create_by`, `is_deleted`) VALUES
(1, 'admin', '$2a$10$O9SXJ2.LagmX4bfy0vLKzewgK4Ige56YJrauiRuftfdBUTx4N.eMK', '超级管理员', 1, '内置超级管理员', 'system', 0),
(2, 'user',  '$2a$10$O9SXJ2.LagmX4bfy0vLKzewgK4Ige56YJrauiRuftfdBUTx4N.eMK', '普通用户',   1, '内置普通用户',   'system', 0),
(3, 'demo',  '$2a$10$bXYwcr.AyeVtHu4Y71HIw.Aal48Gr66zbghxDm/hL.xZSugzcLUoe', '演示账号',   1, '内置演示账号，仅可查看不可操作', 'system', 0);

-- ============================================================
-- 角色数据
-- ============================================================
REPLACE INTO `sys_role` (`id`, `role_name`, `role_key`, `role_sort`, `status`, `create_by`, `is_deleted`) VALUES
(1, '超级管理员', 'admin', 1, 1, 'system', 0),
(2, '普通用户',   'user',  2, 1, 'system', 0),
(3, '演示账号',   'demo',  3, 1, 'system', 0);

-- ============================================================
-- 用户-角色关联 (admin -> 超级管理员, user -> 普通用户)
-- ============================================================
REPLACE INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(1, 1),
(2, 2),
(3, 3);

-- ============================================================
-- 菜单/权限数据
-- ============================================================
-- 系统管理 (目录)
REPLACE INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_type`, `path`, `component`, `icon`, `permission`, `order_num`, `visible`, `status`, `create_by`, `is_deleted`) VALUES
-- 系统管理 (目录)
(1,  0,  '系统管理',   'M', '/system',        NULL,                         'Setting',    NULL,                   1, 1, 1, 'system', 0),
-- 系统管理 > 用户管理
(2,  1,  '用户管理',   'C', '/system/user',   'system/user/UserListView',   'UserFilled', 'system:user:list',    1, 1, 1, 'system', 0),
(3,  2,  '新增用户',   'F', NULL,             NULL,                         NULL,         'system:user:add',     1, 1, 1, 'system', 0),
(4,  2,  '编辑用户',   'F', NULL,             NULL,                         NULL,         'system:user:edit',    2, 1, 1, 'system', 0),
(5,  2,  '删除用户',   'F', NULL,             NULL,                         NULL,         'system:user:delete',  3, 1, 1, 'system', 0),
(6,  2,  '导出用户',   'F', NULL,             NULL,                         NULL,         'system:user:export',  4, 1, 1, 'system', 0),
-- 系统管理 > 角色管理
(7,  1,  '角色管理',   'C', '/system/role',   'system/role/RoleListView',   'Avatar',     'system:role:list',    2, 1, 1, 'system', 0),
(8,  7,  '新增角色',   'F', NULL,             NULL,                         NULL,         'system:role:add',     1, 1, 1, 'system', 0),
(9,  7,  '编辑角色',   'F', NULL,             NULL,                         NULL,         'system:role:edit',    2, 1, 1, 'system', 0),
(10, 7,  '删除角色',   'F', NULL,             NULL,                         NULL,         'system:role:delete',  3, 1, 1, 'system', 0),
-- 系统管理 > 菜单管理
(11, 1,  '菜单管理',   'C', '/system/menu',   'system/menu/MenuManageView', 'Menu',       'system:menu:list',    3, 1, 1, 'system', 0),
(12, 11, '新增菜单',   'F', NULL,             NULL,                         NULL,         'system:menu:add',     1, 1, 1, 'system', 0),
(13, 11, '编辑菜单',   'F', NULL,             NULL,                         NULL,         'system:menu:edit',    2, 1, 1, 'system', 0),
(14, 11, '删除菜单',   'F', NULL,             NULL,                         NULL,         'system:menu:delete',  3, 1, 1, 'system', 0),

-- 系统工具 (目录)
(20, 0,  '系统工具',   'M', '/tool',          NULL,                         'Tools',      NULL,                   2, 1, 1, 'system', 0),
-- 系统工具 > 系统配置
(21, 20, '系统配置',   'C', '/tool/config',   'system/config/ConfigListView','SetUp',      'system:config:list',  1, 1, 1, 'system', 0),
(22, 21, '新增配置',   'F', NULL,             NULL,                         NULL,         'system:config:add',   1, 1, 1, 'system', 0),
(23, 21, '编辑配置',   'F', NULL,             NULL,                         NULL,         'system:config:edit',  2, 1, 1, 'system', 0),
(24, 21, '删除配置',   'F', NULL,             NULL,                         NULL,         'system:config:delete',3, 1, 1, 'system', 0),
-- 系统工具 > 字典管理
(25, 20, '字典管理',   'C', '/tool/dict',     'system/dict/DictManageView', 'Notebook',   'system:dict:list',    2, 1, 1, 'system', 0),
(26, 25, '新增字典',   'F', NULL,             NULL,                         NULL,         'system:dict:add',     1, 1, 1, 'system', 0),
(27, 25, '编辑字典',   'F', NULL,             NULL,                         NULL,         'system:dict:edit',    2, 1, 1, 'system', 0),
(28, 25, '删除字典',   'F', NULL,             NULL,                         NULL,         'system:dict:delete',  3, 1, 1, 'system', 0);

-- 系统监控 (目录)
REPLACE INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_type`, `path`, `component`, `icon`, `permission`, `order_num`, `visible`, `status`, `create_by`, `is_deleted`) VALUES
(30, 0,  '系统监控',   'M', '/monitor',             NULL,                                 'Monitor',    NULL,                   3, 1, 1, 'system', 0),
-- 系统监控 > 登录日志
(31, 30, '登录日志',   'C', '/monitor/login-log',   'system/log/LoginLogView',           'UserFilled', 'system:log:list',    1, 1, 1, 'system', 0),
(32, 31, '清空日志',   'F', NULL,                   NULL,                                 NULL,         'system:login-log:delete',  1, 1, 1, 'system', 0),
-- 系统监控 > 操作日志
(33, 30, '操作日志',   'C', '/monitor/operation-log','system/log/OperationLogView',       'Document',   'system:log:list',    2, 1, 1, 'system', 0),
(34, 33, '清空日志',   'F', NULL,                   NULL,                                 NULL,         'system:operation-log:delete',  1, 1, 1, 'system', 0),
-- 系统监控 > 接口日志
(35, 30, '接口日志',   'C', '/monitor/api-log',      'system/log/ApiLogView',            'Connection', 'system:log:list',    3, 1, 1, 'system', 0),
(36, 35, '清空日志',   'F', NULL,                   NULL,                                 NULL,         'system:api-log:delete',  1, 1, 1, 'system', 0);

REPLACE INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6),
(1, 7), (1, 8), (1, 9), (1, 10),
(1, 11), (1, 12), (1, 13), (1, 14),
(1, 20), (1, 21), (1, 22), (1, 23), (1, 24),
(1, 25), (1, 26), (1, 27), (1, 28),
(1, 30), (1, 31), (1, 32), (1, 33), (1, 34), (1, 35), (1, 36);

-- 普通用户只有查看权限
REPLACE INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(2, 1), (2, 2), (2, 7), (2, 11), (2, 20), (2, 21), (2, 25),
(2, 30), (2, 31), (2, 33), (2, 35);

-- 演示账号：仅查看，无任何增删改权限（v-permission 指令自动移除操作按钮）
REPLACE INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(3, 1), (3, 2), (3, 7), (3, 11), (3, 20), (3, 21), (3, 25),
(3, 30), (3, 31), (3, 33), (3, 35);

-- ============================================================
-- 系统配置数据
-- ============================================================
REPLACE INTO `sys_config` (`id`, `config_name`, `config_key`, `config_value`, `default_value`, `config_type`, `remark`, `create_by`, `is_deleted`) VALUES
(1, '系统名称',       'sys_name',          '舞宇开发框架',         '舞宇开发框架',         0, '系统显示名称',                     'system', 0),
(2, '系统版本',       'sys_version',       '1.0.0',                '1.0.0',                0, '当前版本号',                       'system', 0),
(3, '登录页设计',     'sys_login_design',  'default',              'default',              0, '登录页设计方案(支持多套)',           'system', 0),
(4, '验证码开关',     'sys_captcha',       'false',                'false',                1, '是否开启登录验证码',                'system', 0),
(5, '用户初始密码',   'sys_user_init_pwd', '123456',               '123456',               0, '新建用户的默认密码',                'system', 0),
(6, '数据维护面板',   'sys_data_panel',    'true',                 'true',                 1, '登录页是否显示数据维护入口',         'system', 0),
(7, '主题主色',       'sys_primary_color', '#3b82f6',              '#3b82f6',              0, '系统主题色(十六进制)',              'system', 0),
(8, '成功色',         'sys_success_color', '#10b981',              '#10b981',              0, '成功状态色',                       'system', 0),
(9, '警告色',         'sys_warning_color', '#f59e0b',              '#f59e0b',              0, '警告状态色',                       'system', 0),
(10,'危险色',         'sys_danger_color',  '#ef4444',              '#ef4444',              0, '危险/错误状态色',                  'system', 0);

-- ============================================================
-- 字典数据
-- ============================================================
-- 用户性别 (字典类型)
REPLACE INTO `sys_dict` (`id`, `parent_id`, `dict_name`, `dict_type`, `dict_value`, `dict_sort`, `css_class`, `status`, `create_by`, `is_deleted`) VALUES
(100, 0, '用户性别', 'sys_user_gender', NULL,  1, NULL,              1, 'system', 0),
(101, 100, '男',     NULL,              '0',   1, 'el-tag--info',    1, 'system', 0),
(102, 100, '女',     NULL,              '1',   2, 'el-tag--danger',  1, 'system', 0),
(103, 100, '未知',   NULL,              '2',   3, 'el-tag--warning', 1, 'system', 0);

-- 用户状态
REPLACE INTO `sys_dict` (`id`, `parent_id`, `dict_name`, `dict_type`, `dict_value`, `dict_sort`, `css_class`, `status`, `create_by`, `is_deleted`) VALUES
(200, 0, '用户状态', 'sys_user_status', NULL,  1, NULL,              1, 'system', 0),
(201, 200, '启用',   NULL,              '1',   1, 'el-tag--success', 1, 'system', 0),
(202, 200, '禁用',   NULL,              '0',   2, 'el-tag--danger',  1, 'system', 0);

-- 登录页设计方案（供 sys_login_design 配置项引用）
REPLACE INTO `sys_dict` (`id`, `parent_id`, `dict_name`, `dict_type`, `dict_value`, `dict_sort`, `css_class`, `status`, `create_by`, `is_deleted`) VALUES
(300, 0,   '登录页设计', 'sys_login_design', NULL,       1, NULL, 1, 'system', 0),
(301, 300, '默认风格',   NULL,              'default',   1, NULL, 1, 'system', 0),
(302, 300, '玻璃风格',   NULL,              'glass',     2, NULL, 1, 'system', 0),
(303, 300, '分割风格',   NULL,              'split',     3, NULL, 1, 'system', 0),
(304, 300, '霓虹风格',   NULL,              'neon',      4, NULL, 1, 'system', 0),
(305, 300, '海浪风格',   NULL,              'waves',     5, NULL, 1, 'system', 0),
(306, 300, '星空风格',   NULL,              'space',     6, NULL, 1, 'system', 0),
(307, 300, '极简风格',   NULL,              'minimal',   7, NULL, 1, 'system', 0),
(308, 300, '教务系统',   NULL,              'edu',       8, NULL, 1, 'system', 0),
(309, 300, '水果商城',   NULL,              'fruit',     9, NULL, 1, 'system', 0),
(310, 300, '成绩管理',   NULL,              'grade',    10, NULL, 1, 'system', 0),
(311, 300, '图书馆',     NULL,              'library',  11, NULL, 1, 'system', 0),
(312, 300, '科技炫酷',   NULL,              'cyber',    12, NULL, 1, 'system', 0);

-- 系统开关（供 sys_captcha 等配置项引用）
REPLACE INTO `sys_dict` (`id`, `parent_id`, `dict_name`, `dict_type`, `dict_value`, `dict_sort`, `css_class`, `status`, `create_by`, `is_deleted`) VALUES
(400, 0,   '系统开关',   'sys_switch',    NULL,       1, NULL, 1, 'system', 0),
(401, 400, '开启',       NULL,            'true',     1, NULL, 1, 'system', 0),
(402, 400, '关闭',       NULL,            'false',    2, NULL, 1, 'system', 0);

-- 数据维护操作类型（供登录页数据维护面板使用）
REPLACE INTO `sys_dict` (`id`, `parent_id`, `dict_name`, `dict_type`, `dict_value`, `dict_sort`, `css_class`, `status`, `create_by`, `is_deleted`) VALUES
(500, 0,   '数据操作',         'sys_data_action', NULL,                 1, NULL,              1, 'system', 0),
(501, 500, '重置种子数据',     NULL,              'reset_seed',         1, 'el-tag--warning', 1, 'system', 0),
(502, 500, '初始化数据库',     NULL,              'init_database',      2, 'el-tag--danger',  1, 'system', 0),
(503, 500, '清理全部数据',     NULL,              'clean_database',     3, 'el-tag--info',    1, 'system', 0);

-- ============================================================
-- 用户导航设置（默认值，仅首次导入时生效）
-- REPLACE INTO 通过唯一键 uk_user_setting (user_id, setting_key) 实现幂等
-- ============================================================
-- ============================================================
-- UI 主题配置（12 套登录页设计各自对应的页面元素风格）
-- ============================================================
CREATE TABLE IF NOT EXISTS `sys_ui_theme` (
    `id`           BIGINT(20)   NOT NULL AUTO_INCREMENT  COMMENT 'ID',
    `design_key`   VARCHAR(50)  NOT NULL                 COMMENT '关联登录页设计Key',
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

REPLACE INTO `sys_ui_theme` (`design_key`, `border_radius`, `font_family`, `shadow_style`, `input_style`, `is_system`, `create_by`) VALUES
('default', 'rounded', 'sans',   'subtle',   'outline',   1, 'system'),
('split',   'rounded', 'sans',   'elevated', 'filled',    1, 'system'),
('glass',   'pill',    'sans',   'elevated', 'filled',    1, 'system'),
('neon',    'sharp',   'mono',   'elevated', 'outline',   1, 'system'),
('waves',   'rounded', 'serif',  'subtle',   'filled',    1, 'system'),
('space',   'pill',    'mono',   'elevated', 'outline',   1, 'system'),
('minimal', 'sharp',   'sans',   'flat',     'underline', 1, 'system'),
('edu',     'sharp',   'sans',   'subtle',   'outline',   1, 'system'),
('fruit',   'pill',    'sans',   'elevated', 'filled',    1, 'system'),
('grade',   'sharp',   'sans',   'flat',     'underline', 1, 'system'),
('library', 'sharp',   'serif',  'flat',     'underline', 1, 'system'),
('cyber',   'sharp',   'mono',   'elevated', 'outline',   1, 'system');

REPLACE INTO `sys_user_setting` (`user_id`, `setting_key`, `setting_value`) VALUES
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
(2, 'showBreadcrumb', 'true'),
(3, 'theme',          'light'),
(3, 'layoutSize',     'default'),
(3, 'fixedHeader',    'true'),
(3, 'showLogo',       'true'),
(3, 'showTagsView',   'true'),
(3, 'showBreadcrumb', 'true');
