package com.wuyu.common.constant;

/**
 * 用户相关常量
 */
public class UserConstants {

    /** 用户状态：正常 */
    public static final int USER_STATUS_ENABLED = 1;

    /** 用户状态：禁用 */
    public static final int USER_STATUS_DISABLED = 0;

    /** 角色：超级管理员标识 */
    public static final String ROLE_ADMIN = "admin";

    /** 角色：演示账号标识 */
    public static final String ROLE_DEMO = "demo";

    /** 性别：男 */
    public static final int GENDER_MALE = 0;

    /** 性别：女 */
    public static final int GENDER_FEMALE = 1;

    /** 性别：未知 */
    public static final int GENDER_UNKNOWN = 2;

    /** 用户名最小长度 */
    public static final int USERNAME_MIN_LENGTH = 2;

    /** 用户名最大长度 */
    public static final int USERNAME_MAX_LENGTH = 20;

    /** 密码最小长度 */
    public static final int PASSWORD_MIN_LENGTH = 6;

    /** 密码最大长度 */
    public static final int PASSWORD_MAX_LENGTH = 20;
}
