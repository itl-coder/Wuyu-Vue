package com.wuyu.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wuyu.common.exception.BusinessException;
import com.wuyu.common.exception.ErrorCode;
import com.wuyu.common.utils.SecurityUtils;
import com.wuyu.framework.redis.RedisCache;
import com.wuyu.system.entity.SysRole;
import com.wuyu.system.entity.SysRoleMenu;
import com.wuyu.system.entity.SysUserRole;
import com.wuyu.system.mapper.SysRoleMapper;
import com.wuyu.system.mapper.SysRoleMenuMapper;
import com.wuyu.system.mapper.SysUserRoleMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 角色Service
 */
@Slf4j
@Service
public class SysRoleService {

    private final SysRoleMapper roleMapper;
    private final SysRoleMenuMapper roleMenuMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final RedisCache redisCache;

    public SysRoleService(SysRoleMapper roleMapper,
                          SysRoleMenuMapper roleMenuMapper,
                          SysUserRoleMapper userRoleMapper,
                          RedisCache redisCache) {
        this.roleMapper = roleMapper;
        this.roleMenuMapper = roleMenuMapper;
        this.userRoleMapper = userRoleMapper;
        this.redisCache = redisCache;
    }

    /**
     * 查询所有角色
     */
    public List<SysRole> listRoles() {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(SysRole::getRoleSort);
        return roleMapper.selectList(wrapper);
    }

    /**
     * 根据ID查询角色
     */
    public SysRole getRoleById(Long id) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException(ErrorCode.ROLE_NOT_FOUND);
        }
        return role;
    }

    /**
     * 新增角色
     */
    @Transactional(rollbackFor = Exception.class)
    public void addRole(SysRole role) {
        checkRoleKeyUnique(role.getRoleKey());
        role.setCreateBy(SecurityUtils.getUsername());
        roleMapper.insert(role);
    }

    /**
     * 更新角色
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateRole(SysRole role) {
        SysRole existRole = getRoleById(role.getId());
        if (!existRole.getRoleKey().equals(role.getRoleKey())) {
            checkRoleKeyUnique(role.getRoleKey());
        }
        role.setUpdateBy(SecurityUtils.getUsername());
        roleMapper.updateById(role);
    }

    /**
     * 删除角色（同时删除关联数据）
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteRoles(List<Long> ids) {
        for (Long roleId : ids) {
            // 检查角色下是否有用户
            LambdaQueryWrapper<SysUserRole> urWrapper = new LambdaQueryWrapper<>();
            urWrapper.eq(SysUserRole::getRoleId, roleId);
            if (userRoleMapper.selectCount(urWrapper) > 0) {
                SysRole role = roleMapper.selectById(roleId);
                throw new BusinessException(ErrorCode.ROLE_HAS_USERS,
                        "角色【" + (role != null ? role.getRoleName() : roleId) + "】下存在用户，无法删除");
            }
            // 删除角色-菜单关联
            roleMenuMapper.deleteByRoleId(roleId);
            // 删除角色
            roleMapper.deleteById(roleId);

            // 强制该角色下所有用户下线
            List<SysUserRole> userRoles = userRoleMapper.selectList(
                    new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getRoleId, roleId));
            for (SysUserRole ur : userRoles) {
                redisCache.deleteUserSessions(ur.getUserId());
            }
            log.info("[权限刷新] 角色 {} 被删除，已清除 {} 个用户的会话", roleId, userRoles.size());
        }
    }

    /**
     * 为角色分配菜单权限
     */
    @Transactional(rollbackFor = Exception.class)
    public void assignMenus(Long roleId, List<Long> menuIds) {
        // 先删除旧关联
        roleMenuMapper.deleteByRoleId(roleId);
        // 批量插入新关联
        if (menuIds != null && !menuIds.isEmpty()) {
            List<SysRoleMenu> list = new ArrayList<>();
            for (Long menuId : menuIds) {
                SysRoleMenu rm = new SysRoleMenu();
                rm.setRoleId(roleId);
                rm.setMenuId(menuId);
                list.add(rm);
            }
            roleMenuMapper.batchInsert(list);
        }

        // 权限变更 → 强制该角色下所有用户下线，重新登录后生效
        List<SysUserRole> userRoles = userRoleMapper.selectList(
                new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getRoleId, roleId));
        for (SysUserRole ur : userRoles) {
            redisCache.deleteUserSessions(ur.getUserId());
        }
        log.info("[权限刷新] 角色 {} 权限变更，已清除 {} 个用户的会话", roleId, userRoles.size());
    }

    /**
     * 查询角色的菜单ID列表
     */
    public List<Long> getRoleMenuIds(Long roleId) {
        LambdaQueryWrapper<SysRoleMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRoleMenu::getRoleId, roleId);
        return roleMenuMapper.selectList(wrapper).stream()
                .map(SysRoleMenu::getMenuId)
                .toList();
    }

    private void checkRoleKeyUnique(String roleKey) {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getRoleKey, roleKey);
        if (roleMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ErrorCode.ROLE_KEY_EXISTS);
        }
    }
}
