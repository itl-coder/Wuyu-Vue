package com.wuyu.common.exception;

import lombok.Getter;

/**
 * 业务异常 —— 预期内的异常，需要向用户展示具体错误信息
 * <p>
 * 设计决策：
 * - 继承RuntimeException：非受检异常，Spring默认回滚事务
 * - 携带ErrorCode：GlobalExceptionHandler根据code决定HTTP状态码
 * - 与ServiceException的区别：BusinessException是"用户能理解的错误"，
 *   ServiceException是"需要日志记录的技术错误"
 * <p>
 * 使用示例：
 * throw new BusinessException(ErrorCode.USER_PASSWORD_ERROR);
 * throw new BusinessException(ErrorCode.USER_NOT_FOUND, "用户admin不存在");
 */
@Getter
public class BusinessException extends RuntimeException {

    private final int code;
    private final String message;

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.code = errorCode.getCode();
        this.message = errorCode.getMessage();
    }

    public BusinessException(ErrorCode errorCode, String customMessage) {
        super(customMessage);
        this.code = errorCode.getCode();
        this.message = customMessage;
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }
}
