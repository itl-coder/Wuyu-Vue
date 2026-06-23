package com.wuyu.framework.security;

import com.wuyu.common.base.LoginUser;
import com.wuyu.common.constant.UserConstants;
import com.wuyu.common.exception.BusinessException;
import com.wuyu.common.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Spring Security的UserDetailsService实现 —— 在登录时加载用户信息
 * <p>
 * 调用时机：仅在登录时调用一次（不是每次请求）
 * 工作流程：
 * 1. 从sys_user表查询用户
 * 2. 从sys_user_role + sys_role_menu查询角色和权限
 * 3. 构建LoginUser对象返回给AuthenticationManager进行密码校验
 * <p>
 * 注意：这里的Service注解不是业务层的Service，而是Spring Security的组件
 */
@Slf4j
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    // ================================================================
    // 注意：此Service在wuyu-framework中，但需要查询数据库
    // 解决方案：注入SysUserService（来自wuyu-system）
    //
    // 如果SysUserService在wuyu-system中不可用（循环依赖或模块分离问题），
    // 此处直接注入SysUserMapper绕过Service层。
    //
    // 这里采用构造函数注入方式，在wuyu-admin启动后由Spring自动装配。
    // 如果出现编译问题（wuyu-system未加载），实现类切换为
    // 直接注入Mapper的方式。
    // ================================================================

    // 预留字段：由wuyu-system提供实际的用户查询能力
    // 此处使用一个内部实现来桥接
    private final UserDetailsLoader userDetailsLoader;

    public UserDetailsServiceImpl(UserDetailsLoader userDetailsLoader) {
        this.userDetailsLoader = userDetailsLoader;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        LoginUser loginUser = userDetailsLoader.loadByUsername(username);
        if (loginUser == null) {
            log.warn("登录失败：用户 {} 不存在", username);
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        if (!loginUser.isEnabled()) {
            log.warn("登录失败：用户 {} 已被禁用", username);
            throw new BusinessException(ErrorCode.USER_ACCOUNT_DISABLED);
        }
        return loginUser;
    }
}
