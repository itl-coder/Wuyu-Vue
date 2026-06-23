package com.wuyu.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.wuyu.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 系统菜单/权限实体
 * <p>
 * menu_type 三种类型：
 * - M (Directory)：目录，侧边栏分组，无实际页面
 * - C (Menu)：菜单，对应一个Vue页面路由
 * - F (Button)：按钮，对应一个权限字符串（如 system:user:add）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_menu")
public class SysMenu extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 父菜单ID（0=根节点） */
    private Long parentId;

    /** 菜单名称 */
    private String menuName;

    /** 菜单类型：M=目录, C=菜单, F=按钮 */
    private String menuType;

    /** 路由路径（如 /system/user） */
    private String path;

    /** 组件路径（如 system/user/UserListView） */
    private String component;

    /** 图标名称（Element Plus图标） */
    private String icon;

    /** 权限字符串（如 system:user:list，仅F类型有值） */
    private String permission;

    /** 显示排序 */
    private Integer orderNum;

    /** 是否在侧边栏可见：0=隐藏, 1=可见 */
    private Integer visible;

    /** 状态：0=禁用, 1=启用 */
    private Integer status;

    /** 备注 */
    private String remark;

    /** 子菜单列表（仅用于树形展示，非数据库字段） */
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private List<SysMenu> children;
}
