package com.wuyu.common.constant;

/**
 * 框架全局常量
 * <p>
 * 设计决策：所有常量集中管理，避免魔法值散落各处
 */
public class Constants {

    /** Token请求头Key */
    public static final String TOKEN_HEADER = "Authorization";

    /** Token前缀 */
    public static final String TOKEN_PREFIX = "Bearer ";

    /** Token有效期（毫秒）：24小时 */
    public static final long TOKEN_EXPIRE_TIME = 24 * 60 * 60 * 1000L;

    /** 验证码Redis Key前缀 */
    public static final String CAPTCHA_CODE_KEY = "captcha:";

    /** 系统用户Redis Key前缀 */
    public static final String LOGIN_USER_KEY = "login_user:";

    /** 默认分页大小 */
    public static final int DEFAULT_PAGE_SIZE = 10;

    /** 最大分页大小（防止一次查询太多数据） */
    public static final int MAX_PAGE_SIZE = 100;

    /** 资源映射前缀（静态文件） */
    public static final String RESOURCE_PREFIX = "/profile";

    /** 全部权限标识（超级管理员拥有） */
    public static final String ALL_PERMISSIONS = "*:*:*";
}
