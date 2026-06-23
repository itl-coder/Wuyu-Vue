package com.wuyu.common.utils;

import com.wuyu.common.base.LoginUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Spring Security工具类 —— 获取当前登录用户信息
 * <p>
 * 设计决策：
 * - 所有方法从SecurityContextHolder读取，这是Spring Security的全局安全上下文
 * - JwtAuthenticationFilter在每次请求时将用户信息设置到SecurityContext中
 * - 提供静态方法便于在任何地方调用（包括非Controller层）
 */
public class SecurityUtils {

    /**
     * 获取当前登录用户的Authentication对象
     */
    public static Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    /**
     * 获取当前登录用户信息
     *
     * @return LoginUser（未登录返回null）
     */
    public static LoginUser getLoginUser() {
        Authentication authentication = getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser) {
            return (LoginUser) authentication.getPrincipal();
        }
        return null;
    }

    /**
     * 获取当前用户ID
     *
     * @return 用户ID（未登录返回null）
     */
    public static Long getUserId() {
        LoginUser loginUser = getLoginUser();
        return loginUser != null ? loginUser.getUserId() : null;
    }

    /**
     * 获取当前用户名
     *
     * @return 用户名（未登录返回null）
     */
    public static String getUsername() {
        LoginUser loginUser = getLoginUser();
        return loginUser != null ? loginUser.getUsername() : null;
    }

    /**
     * 判断当前用户是否为超级管理员
     * 超级管理员拥有所有权限，跳过权限检查
     */
    public static boolean isAdmin() {
        LoginUser loginUser = getLoginUser();
        if (loginUser == null || loginUser.getRoles() == null) return false;
        return loginUser.getRoles().contains("admin");
    }

    /**
     * 判断当前用户是否为演示账号
     * 演示账号仅可查看数据，禁止任何写操作（包括数据库初始化/重置）
     */
    public static boolean isDemo() {
        LoginUser loginUser = getLoginUser();
        if (loginUser == null || loginUser.getRoles() == null) return false;
        return loginUser.getRoles().contains("demo");
    }
}
