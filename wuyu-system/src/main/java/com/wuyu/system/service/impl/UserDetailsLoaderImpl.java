package com.wuyu.system.service.impl;

import com.wuyu.common.base.LoginUser;
import com.wuyu.framework.security.UserDetailsLoader;
import com.wuyu.system.entity.SysMenu;
import com.wuyu.system.entity.SysUser;
import com.wuyu.system.mapper.SysMenuMapper;
import com.wuyu.system.mapper.SysUserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * UserDetailsLoader 实现 — 桥接 wuyu-framework 和 wuyu-system
 *
 * <h3>权限加载策略（所有用户统一路径）</h3>
 * <ol>
 *   <li>从 sys_user 查询用户信息</li>
 *   <li>从 sys_user_role + sys_role_menu 查询角色和权限</li>
 *   <li>所有用户（含超级管理员）均按角色分配加载权限</li>
 * </ol>
 *
 * <h3>超级管理员如何拥有全部权限？</h3>
 * <p>
 * 种子数据中 admin 角色被分配了所有菜单 → admin 用户自然会查询到全部权限。
 * 如果从 admin 角色的菜单分配中移除某些菜单 → admin 用户权限立即缩减，
 * 下次登录即可生效，与普通用户行为完全一致。
 * <p>
 * 不再使用硬编码 "admin" 用户名判断 + 无条件赋予全部权限的旧逻辑。
 */
@Slf4j
@Component
public class UserDetailsLoaderImpl implements UserDetailsLoader {

    private final SysUserMapper userMapper;
    private final SysMenuMapper menuMapper;

    public UserDetailsLoaderImpl(SysUserMapper userMapper, SysMenuMapper menuMapper) {
        this.userMapper = userMapper;
        this.menuMapper = menuMapper;
    }

    @Override
    public LoginUser loadByUsername(String username) {
        // 1. 查询用户
        SysUser user = userMapper.selectByUsername(username);
        if (user == null) {
            return null;
        }

        // 2. 构建 LoginUser
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(user.getId());
        loginUser.setUsername(user.getUsername());
        loginUser.setPassword(user.getPassword());
        loginUser.setNickname(user.getNickname());
        loginUser.setAvatar(user.getAvatar());
        loginUser.setEnabled(user.getStatus() == 1);

        // 3. 加载角色（所有用户统一路径）
        List<String> roleKeys = userMapper.selectRoleKeysByUserId(user.getId());
        Set<String> roles = new HashSet<>(roleKeys);
        loginUser.setRoles(roles);

        // 4. 加载权限（所有用户统一路径 — 通过 sys_role_menu 关联）
        //    超级管理员：种子数据中 admin 角色已分配所有菜单 → 查询到全部权限
        //    普通管理员：只能查询到被分配的权限
        Set<String> permissions = loadPermissions(user.getId(), username);
        loginUser.setPermissions(permissions);

        log.info("用户 {} 登录，角色: {}, 权限数: {}", username, roles, permissions.size());
        return loginUser;
    }

    /**
     * 统一权限加载 — 按角色关联查询，所有用户一视同仁
     */
    private Set<String> loadPermissions(Long userId, String username) {
        // 从 sys_role_menu 关联查询该用户的所有权限
        List<String> permList = userMapper.selectPermissionsByUserId(userId);
        Set<String> permissions = new HashSet<>(permList);

        // 检查该用户是否通过角色分配了所有菜单（即"超级管理员"）
        // 如果分配了所有菜单，添加 * 和 *:*:* 通配符（前端 v-permission 使用）
        boolean isFullAdmin = hasAllMenus(userId);
        if (isFullAdmin) {
            permissions.add("*");
            permissions.add("*:*:*");
            log.info("用户 {} 拥有所有菜单权限，授予通配符 *", username);
        }

        return permissions;
    }

    /**
     * 检查用户是否通过角色分配拥有所有菜单
     * <p>
     * 判断标准：用户拥有的菜单数 >= 数据库中所有菜单数。
     * 这不是判断"是不是 admin"，而是判断"角色分配是否覆盖了全部菜单"。
     */
    private boolean hasAllMenus(Long userId) {
        List<SysMenu> allMenus = menuMapper.selectAllMenus();
        if (allMenus.isEmpty()) return false;

        // 统计所有带权限标识的菜单
        long totalMenus = allMenus.stream()
                .filter(m -> m.getPermission() != null && !m.getPermission().isEmpty())
                .count();

        // 统计该用户通过角色分配拥有的菜单
        List<SysMenu> userMenus = menuMapper.selectMenusByUserId(userId);
        long userMenuCount = userMenus.stream()
                .filter(m -> m.getPermission() != null && !m.getPermission().isEmpty())
                .count();

        return userMenuCount >= totalMenus;
    }
}
