package com.wuyu.framework.security;

import com.wuyu.common.base.LoginUser;

/**
 * 用户详情加载器接口
 * <p>
 * 设计决策：wuyu-framework 定义了认证流程，但具体的数据库查询
 * 需要 wuyu-system 中的 Mapper 来完成。这个接口是两者的解耦点。
 * <p>
 * wuyu-system 模块提供一个实现类，通过 Spring 自动注入到这里。
 * 这样 framework 不需要依赖 system 的具体实现。
 */
@FunctionalInterface
public interface UserDetailsLoader {

    /**
     * 根据用户名加载用户信息（包含角色和权限）
     *
     * @param username 用户名
     * @return LoginUser（含role和permission），未找到返回null
     */
    LoginUser loadByUsername(String username);
}
