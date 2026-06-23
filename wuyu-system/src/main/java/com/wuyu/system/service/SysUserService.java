package com.wuyu.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wuyu.common.exception.BusinessException;
import com.wuyu.common.exception.ErrorCode;
import com.wuyu.common.utils.SecurityUtils;
import com.wuyu.common.utils.StringUtils;
import com.wuyu.framework.redis.RedisCache;
import com.wuyu.system.entity.SysUser;
import com.wuyu.system.entity.SysUserRole;
import com.wuyu.system.mapper.SysUserMapper;
import com.wuyu.system.mapper.SysUserRoleMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户Service —— 用户业务逻辑
 * <p>
 * 设计决策：不使用MyBatis-Plus的IService/ServiceImpl继承，
 * 每个Service只声明自己需要的方法，直接注入Mapper，代码路径更透明
 */
@Slf4j
@Service
public class SysUserService {

    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final PasswordEncoder passwordEncoder;
    private final RedisCache redisCache;

    public SysUserService(SysUserMapper userMapper,
                          SysUserRoleMapper userRoleMapper,
                          PasswordEncoder passwordEncoder,
                          RedisCache redisCache) {
        this.userMapper = userMapper;
        this.userRoleMapper = userRoleMapper;
        this.passwordEncoder = passwordEncoder;
        this.redisCache = redisCache;
    }

    /**
     * 分页查询用户列表
     */
    public Page<SysUser> listUsers(int pageNum, int pageSize, String keyword) {
        Page<SysUser> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        // 关键字搜索：匹配用户名或昵称
        if (StringUtils.isNotEmpty(keyword)) {
            wrapper.and(w -> w
                    .like(SysUser::getUsername, keyword)
                    .or()
                    .like(SysUser::getNickname, keyword));
        }
        wrapper.orderByAsc(SysUser::getCreateTime);
        return userMapper.selectPage(page, wrapper);
    }

    /**
     * 根据ID查询用户
     */
    public SysUser getUserById(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        return user;
    }

    /**
     * 新增用户
     */
    @Transactional(rollbackFor = Exception.class)
    public void addUser(SysUser user) {
        // 检查用户名唯一性
        checkUsernameUnique(user.getUsername());

        // 密码加密
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setStatus(1);
        user.setCreateBy(SecurityUtils.getUsername());
        userMapper.insert(user);
    }

    /**
     * 更新用户
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(SysUser user) {
        SysUser existUser = getUserById(user.getId());

        // 如果修改了用户名，检查唯一性
        if (!existUser.getUsername().equals(user.getUsername())) {
            checkUsernameUnique(user.getUsername());
        }

        // 如果密码不为空，加密后更新
        if (StringUtils.isNotEmpty(user.getPassword())) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            user.setPassword(null); // 不更新密码
        }

        user.setUpdateBy(SecurityUtils.getUsername());
        userMapper.updateById(user);

        // 如果用户被禁用，强制下线所有会话
        if (user.getStatus() != null && user.getStatus() == 0) {
            redisCache.deleteUserSessions(user.getId());
            log.info("[权限刷新] 用户 {} 被禁用，已清除所有会话", user.getId());
        }
    }

    /**
     * 删除用户（逻辑删除，支持批量）
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteUsers(List<Long> ids) {
        for (Long id : ids) {
            // 删除用户-角色关联
            LambdaQueryWrapper<SysUserRole> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysUserRole::getUserId, id);
            userRoleMapper.delete(wrapper);
            // 逻辑删除用户
            userMapper.deleteById(id);
            // 强制下线
            redisCache.deleteUserSessions(id);
            log.info("[权限刷新] 用户 {} 被删除，已清除所有会话", id);
        }
    }

    /**
     * 重置用户密码
     */
    public void resetPassword(Long userId, String newPassword) {
        SysUser user = new SysUser();
        user.setId(userId);
        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
        // 密码修改后强制下线所有设备
        redisCache.deleteUserSessions(userId);
        log.info("[权限刷新] 用户 {} 密码被重置，已清除所有会话", userId);
    }

    /**
     * 判断用户是否为超级管理员
     */
    public boolean isAdmin(Long userId) {
        List<String> roles = userMapper.selectRoleKeysByUserId(userId);
        return roles.contains("admin");
    }

    /**
     * 检查用户名唯一性
     */
    private void checkUsernameUnique(String username) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, username);
        if (userMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ErrorCode.USER_USERNAME_EXISTS);
        }
    }
}
