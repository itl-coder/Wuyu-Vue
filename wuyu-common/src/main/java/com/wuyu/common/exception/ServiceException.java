package com.wuyu.common.exception;

import lombok.Getter;

/**
 * 服务层异常 —— 非预期的技术异常，通常需要日志告警
 * <p>
 * 与BusinessException的区别：
 * - BusinessException: 用户行为导致（密码错误、账号禁用）→ 给用户看错误信息
 * - ServiceException: 系统内部错误（数据库连接失败、文件写入失败）→ 记录日志，给用户通用错误提示
 */
@Getter
public class ServiceException extends RuntimeException {

    private final int code;

    public ServiceException(String message) {
        super(message);
        this.code = ErrorCode.INTERNAL_ERROR.getCode();
    }

    public ServiceException(String message, Throwable cause) {
        super(message, cause);
        this.code = ErrorCode.INTERNAL_ERROR.getCode();
    }
}
