package com.wuyu.system.service;

import com.wuyu.common.exception.BusinessException;
import com.wuyu.common.exception.ErrorCode;
import com.wuyu.common.utils.SecurityUtils;
import com.wuyu.system.dto.MenuTreeNode;
import com.wuyu.system.entity.SysMenu;
import com.wuyu.system.entity.SysRoleMenu;
import com.wuyu.system.mapper.SysMenuMapper;
import com.wuyu.system.mapper.SysRoleMenuMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 菜单Service —— 包含菜单树构建和动态路由转换
 */
@Slf4j
@Service
public class SysMenuService {

    private final SysMenuMapper menuMapper;
    private final SysRoleMenuMapper roleMenuMapper;

    public SysMenuService(SysMenuMapper menuMapper, SysRoleMenuMapper roleMenuMapper) {
        this.menuMapper = menuMapper;
        this.roleMenuMapper = roleMenuMapper;
    }

    // ==================== 菜单CRUD ====================

    /**
     * 查询所有菜单（平铺列表）
     */
    public List<SysMenu> listAllMenus() {
        return menuMapper.selectAllMenus();
    }

    /**
     * 查询所有菜单（树形结构，包含 M/C/F 所有类型）
     * <p>
     * 用于菜单管理页面的树形表格展示。
     * 返回的 SysMenu 中 children 字段已填充，hasChildren 由前端根据 children 自动推断。
     */
    public List<SysMenu> listAllMenusAsTree() {
        List<SysMenu> allMenus = menuMapper.selectAllMenus();
        return buildEntityTree(allMenus);
    }

    /**
     * 根据ID查询菜单
     */
    public SysMenu getMenuById(Long id) {
        SysMenu menu = menuMapper.selectById(id);
        if (menu == null) {
            throw new BusinessException(ErrorCode.MENU_NOT_FOUND);
        }
        return menu;
    }

    /**
     * 新增菜单
     */
    public void addMenu(SysMenu menu) {
        menu.setCreateBy(SecurityUtils.getUsername());
        menuMapper.insert(menu);
    }

    /**
     * 更新菜单
     */
    public void updateMenu(SysMenu menu) {
        menu.setUpdateBy(SecurityUtils.getUsername());
        menuMapper.updateById(menu);
    }

    /**
     * 删除菜单
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteMenu(Long id) {
        // 检查是否有子菜单
        List<SysMenu> allMenus = menuMapper.selectAllMenus();
        boolean hasChildren = allMenus.stream().anyMatch(m -> Objects.equals(m.getParentId(), id));
        if (hasChildren) {
            throw new BusinessException(ErrorCode.MENU_HAS_CHILDREN);
        }
        // 删除角色-菜单关联
        Map<String, Object> map = new HashMap<>();
        map.put("menu_id", id);
        roleMenuMapper.deleteByMap(map);
        // 删除菜单
        menuMapper.deleteById(id);
    }

    // ==================== 菜单树构建 ====================

    /**
     * 构建菜单树（用于菜单管理页面）
     */
    public List<MenuTreeNode> buildMenuTree() {
        List<SysMenu> allMenus = menuMapper.selectAllMenus();
        return buildTree(allMenus);
    }

    /**
     * 获取当前用户的菜单树（用于侧边栏动态路由）
     * <p>
     * 仅返回已分配角色的 M(目录) 和 C(菜单)，不返回 F(按钮)
     * 过滤 visible=0 的隐藏菜单
     * <p>
     * 所有用户（含超级管理员）均通过 sys_role_menu 关联表查询，
     * 未分配至任何角色的菜单不会出现在侧边栏中。
     * 超级管理员角色在种子数据中已分配所有菜单，因此实际效果等同。
     */
    public List<MenuTreeNode> getUserMenuTree(Long userId) {
        // 统一走角色关联查询，未分配至角色的菜单不显示
        List<SysMenu> menus = menuMapper.selectMenusByUserId(userId);

        // 过滤：只要目录和菜单（不要按钮），仅可见，仅启用
        List<SysMenu> filtered = menus.stream()
                .filter(m -> "M".equals(m.getMenuType()) || "C".equals(m.getMenuType()))
                .filter(m -> m.getVisible() != null && m.getVisible() == 1)
                .filter(m -> m.getStatus() != null && m.getStatus() == 1)
                .collect(Collectors.toList());

        return buildTree(filtered);
    }

    /**
     * 获取用户的所有权限字符串（统一按角色分配查询）
     * <p>
     * 所有用户（含超级管理员）均通过 sys_role_menu 关联查询权限。
     * 如果用户的角色分配覆盖了全部菜单，额外添加 * 和 *:*:* 通配符。
     */
    public Set<String> getUserPermissions(Long userId) {
        List<SysMenu> menus = menuMapper.selectMenusByUserId(userId);
        Set<String> permissions = menus.stream()
                .filter(m -> m.getPermission() != null && !m.getPermission().isEmpty())
                .map(SysMenu::getPermission)
                .collect(Collectors.toSet());

        // 如果该用户分配了所有菜单 → 授予通配符
        long totalMenuCount = menuMapper.selectAllMenus().stream()
                .filter(m -> m.getPermission() != null && !m.getPermission().isEmpty())
                .count();
        if (permissions.size() >= totalMenuCount) {
            permissions.add("*");
            permissions.add("*:*:*");
        }

        return permissions;
    }

    // ==================== 私有方法 ====================

    /**
     * 将平铺菜单列表构建为 SysMenu 实体树（用于管理页面的 el-table tree-props）
     * <p>
     * 与 buildTree() 的区别：返回 SysMenu 实体而非 MenuTreeNode DTO，
     * 保留 menuType / permission / orderNum / visible / status 等管理字段。
     */
    private List<SysMenu> buildEntityTree(List<SysMenu> menus) {
        Map<Long, SysMenu> nodeMap = new LinkedHashMap<>();
        List<SysMenu> roots = new ArrayList<>();

        // 第一遍：创建所有节点，暂不初始化 children
        for (SysMenu menu : menus) {
            nodeMap.put(menu.getId(), menu);
        }

        // 第二遍：建立父子关系（延迟初始化 children，避免叶子节点出现空数组）
        for (SysMenu menu : menus) {
            if (menu.getParentId() == 0) {
                roots.add(menu);
            } else {
                SysMenu parent = nodeMap.get(menu.getParentId());
                if (parent != null) {
                    if (parent.getChildren() == null) {
                        parent.setChildren(new ArrayList<>());
                    }
                    parent.getChildren().add(menu);
                }
            }
        }

        // 按 orderNum 排序
        sortEntityTree(roots);
        return roots;
    }

    /**
     * 递归按排序号排列实体树节点
     */
    private void sortEntityTree(List<SysMenu> nodes) {
        nodes.sort(Comparator.comparingInt(m -> m.getOrderNum() != null ? m.getOrderNum() : 0));
        for (SysMenu node : nodes) {
            if (node.getChildren() != null && !node.getChildren().isEmpty()) {
                sortEntityTree(node.getChildren());
            }
        }
    }

    /**
     * 将平铺菜单列表构建为树结构
     */
    private List<MenuTreeNode> buildTree(List<SysMenu> menus) {
        // 平铺列表 → 树
        Map<Long, MenuTreeNode> nodeMap = new HashMap<>();
        List<MenuTreeNode> roots = new ArrayList<>();

        // 第一遍：创建所有节点
        for (SysMenu menu : menus) {
            MenuTreeNode node = new MenuTreeNode();
            node.setId(menu.getId());
            node.setParentId(menu.getParentId());
            node.setName(menu.getMenuName());
            node.setPath(menu.getPath());
            node.setComponent(menu.getComponent());
            node.setIcon(menu.getIcon());
            node.setVisible(menu.getVisible());
            node.setMenuType(menu.getMenuType());

            // 元信息
            MenuTreeNode.MenuMeta meta = new MenuTreeNode.MenuMeta();
            meta.setTitle(menu.getMenuName());
            meta.setIcon(menu.getIcon());
            meta.setNoCache(false);
            node.setMeta(meta);

            nodeMap.put(menu.getId(), node);
        }

        // 第二遍：建立父子关系
        for (SysMenu menu : menus) {
            MenuTreeNode node = nodeMap.get(menu.getId());
            if (menu.getParentId() == 0) {
                roots.add(node);
            } else {
                MenuTreeNode parent = nodeMap.get(menu.getParentId());
                if (parent != null) {
                    parent.getChildren().add(node);
                }
            }
        }

        // 按orderNum排序
        sortTree(roots, menus);
        return roots;
    }

    /**
     * 递归按排序号排列树节点
     */
    private void sortTree(List<MenuTreeNode> nodes, List<SysMenu> sourceMenus) {
        nodes.sort(Comparator.comparingInt(node -> {
            SysMenu menu = sourceMenus.stream()
                    .filter(m -> m.getId().equals(node.getId()))
                    .findFirst().orElse(null);
            return menu != null ? menu.getOrderNum() : 0;
        }));
        for (MenuTreeNode node : nodes) {
            if (!node.getChildren().isEmpty()) {
                sortTree(node.getChildren(), sourceMenus);
            }
        }
    }

}
