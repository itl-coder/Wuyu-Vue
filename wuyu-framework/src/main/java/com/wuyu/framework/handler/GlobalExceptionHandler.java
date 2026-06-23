package com.wuyu.framework.handler;

import com.wuyu.common.exception.BusinessException;
import com.wuyu.common.exception.ErrorCode;
import com.wuyu.common.result.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * 全局异常处理器 —— @RestControllerAdvice拦截所有Controller抛出的异常
 * <p>
 * 设计决策：
 * - 使用@RestControllerAdvice（含@ResponseBody）而非@ControllerAdvice，
 *   因为前后端分离架构下所有响应都是JSON
 * - 异常处理分层：业务异常给用户看详细信息，系统异常给用户通用提示并记录日志
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 业务异常 —— 用户行为导致的，返回具体错误信息
     */
    @ExceptionHandler(BusinessException.class)
    public R<Void> handleBusinessException(BusinessException e) {
        log.warn("业务异常: code={}, message={}", e.getCode(), e.getMessage());
        return R.fail(e.getCode(), e.getMessage());
    }

    /**
     * Spring Security 内部认证服务异常 —— DaoAuthenticationProvider.retrieveUser()
     * 会把 UserDetailsService 抛出的非 UsernameNotFoundException 异常包装为
     * InternalAuthenticationServiceException，导致原始 BusinessException 的 code/msg 丢失。
     * <p>
     * 此处解包原始异常：若 cause 为 BusinessException，直接使用其 code 和 message；
     * 否则按通用认证服务异常处理。
     */
    @ExceptionHandler(InternalAuthenticationServiceException.class)
    public R<Void> handleInternalAuthServiceException(InternalAuthenticationServiceException e) {
        Throwable cause = e.getCause();
        if (cause instanceof BusinessException) {
            BusinessException be = (BusinessException) cause;
            log.warn("认证业务异常(解包): code={}, message={}", be.getCode(), be.getMessage());
            return R.fail(be.getCode(), be.getMessage());
        }
        log.error("认证服务内部异常", e);
        return R.fail(500, "认证服务异常，请联系管理员");
    }

    /**
     * Spring Security 认证异常 —— 账号禁用/密码错误/账号锁定等
     */
    @ExceptionHandler(AuthenticationException.class)
    public R<Void> handleAuthenticationException(AuthenticationException e) {
        log.warn("认证异常: {}", e.getMessage());
        if (e instanceof DisabledException) {
            return R.fail(ErrorCode.USER_ACCOUNT_DISABLED.getMessage());
        }
        if (e instanceof BadCredentialsException) {
            return R.fail(ErrorCode.USER_PASSWORD_ERROR.getMessage());
        }
        return R.fail(401, e.getMessage());
    }

    /**
     * 权限拒绝 —— Spring Security检查失败时抛出
     * <p>
     * 使用 ResponseEntity 确保 HTTP 状态码为 403（而非 200），
     * 这样 ApiAccessLogFilter 才能记录到正确的响应码。
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<R<Void>> handleAccessDeniedException(AccessDeniedException e) {
        log.warn("权限拒绝: {}", e.getMessage());
        return ResponseEntity.status(403).body(R.forbidden("无此操作权限"));
    }

    /**
     * 参数校验失败 —— @Valid校验不通过
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public R<Void> handleValidationException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining("; "));
        log.warn("参数校验失败: {}", message);
        return R.fail(400, message);
    }

    /**
     * 绑定异常 —— 表单参数绑定失败
     */
    @ExceptionHandler(BindException.class)
    public R<Void> handleBindException(BindException e) {
        String message = e.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        log.warn("参数绑定失败: {}", message);
        return R.fail(400, message);
    }

    /**
     * 未知异常 —— 兜底处理器，记录完整堆栈
     */
    @ExceptionHandler(Exception.class)
    public R<Void> handleException(Exception e) {
        log.error("系统未知异常", e);
        return R.fail(500, "服务器内部错误，请联系管理员");
    }
}
