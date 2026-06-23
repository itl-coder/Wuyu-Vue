package com.wuyu.common.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 错误码枚举 —— 统一管理系统所有错误码
 * <p>
 * 编码规则：
 * - 1xxxx：用户相关（10001-10099）
 * - 2xxxx：角色相关（20001-20099）
 * - 3xxxx：菜单相关（30001-30099）
 * - 9xxxx：系统通用（90001-90099）
 * <p>
 * 设计决策：使用枚举而非常量类，因为枚举自带了类型安全和code-msg绑定
 */
@Getter
@AllArgsConstructor
public enum ErrorCode {

    // ========== 通用错误 ==========
    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或Token已过期"),
    FORBIDDEN(403, "无访问权限"),
    NOT_FOUND(404, "资源不存在"),
    INTERNAL_ERROR(500, "服务器内部错误"),

    // ========== 用户相关 1xxxx ==========
    USER_NOT_FOUND(10001, "用户不存在"),
    USER_PASSWORD_ERROR(10002, "用户名或密码错误"),
    USER_ACCOUNT_DISABLED(10003, "账号已被禁用"),
    USER_ACCOUNT_EXPIRED(10004, "账号已过期"),
    USER_USERNAME_EXISTS(10005, "用户名已存在"),
    USER_OLD_PASSWORD_ERROR(10006, "原密码错误"),

    // ========== 角色相关 2xxxx ==========
    ROLE_NOT_FOUND(20001, "角色不存在"),
    ROLE_KEY_EXISTS(20002, "角色标识已存在"),
    ROLE_HAS_USERS(20003, "角色下存在用户，无法删除"),

    // ========== 菜单相关 3xxxx ==========
    MENU_NOT_FOUND(30001, "菜单不存在"),
    MENU_HAS_CHILDREN(30002, "存在子菜单，无法删除"),
    MENU_HAS_ROLE(30003, "菜单已被角色使用，无法删除"),

    // ========== 系统配置 ==========
    CONFIG_KEY_EXISTS(40001, "配置键名已存在"),

    // ========== 字典 ==========
    DICT_TYPE_EXISTS(50001, "字典类型已存在");

    /** 错误码 */
    private final int code;

    /** 错误描述 */
    private final String message;
}
