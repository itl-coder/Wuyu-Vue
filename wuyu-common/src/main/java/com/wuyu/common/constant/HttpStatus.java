package com.wuyu.common.constant;

/**
 * HTTP状态码常量（自定义业务状态码，非Servlet规范码）
 * <p>
 * 与 ErrorCode 的区别：这里是纯静态常量，用于代码中引用；
 * ErrorCode 是枚举，用于统一返回体中的code字段
 */
public class HttpStatus {

    /** 成功 */
    public static final int SUCCESS = 200;

    /** 未认证 */
    public static final int UNAUTHORIZED = 401;

    /** 无权限 */
    public static final int FORBIDDEN = 403;

    /** 资源不存在 */
    public static final int NOT_FOUND = 404;

    /** 系统错误 */
    public static final int ERROR = 500;

    /** 参数校验失败 */
    public static final int BAD_REQUEST = 400;
}
