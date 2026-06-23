package com.wuyu.system.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 菜单树节点 —— 前端动态路由的数据结构
 */
@Data
public class MenuTreeNode {

    /** 菜单ID */
    private Long id;

    /** 父菜单ID */
    private Long parentId;

    /** 菜单名称 */
    private String name;

    /** 路由路径 */
    private String path;

    /** 组件路径 */
    private String component;

    /** 图标 */
    private String icon;

    /** 是否在侧边栏可见：0=隐藏, 1=可见 */
    private Integer visible;

    /** 菜单类型：M=目录, C=菜单, F=按钮 */
    private String menuType;

    /** 路由元信息 */
    private MenuMeta meta;

    /** 子节点 */
    private List<MenuTreeNode> children = new ArrayList<>();

    /**
     * 路由元信息
     */
    @Data
    public static class MenuMeta {
        private String title;
        private String icon;
        private boolean noCache;
        private boolean affix;
    }
}
