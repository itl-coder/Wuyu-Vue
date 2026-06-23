package com.wuyu.system.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wuyu.common.annotation.Log;
import com.wuyu.common.utils.SecurityUtils;
import com.wuyu.system.entity.SysOperationLog;
import com.wuyu.system.service.SysOperationLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

/**
 * 操作日志切面 —— 拦截标注了 @Log 注解的方法，持久化到 sys_operation_log 表
 * <p>
 * 记录内容：操作人、IP、模块、操作类型、请求参数、响应结果、执行耗时、异常信息
 */
@Slf4j
@Aspect
@Component
public class LogAspect {

    private final SysOperationLogService operationLogService;
    private static final ObjectMapper mapper = new ObjectMapper();

    public LogAspect(SysOperationLogService operationLogService) {
        this.operationLogService = operationLogService;
    }

    @Pointcut("@annotation(com.wuyu.common.annotation.Log)")
    public void logPointcut() {}

    @Around("logPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();

        // 1. 获取注解信息
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        Log logAnnotation = method.getAnnotation(Log.class);

        // 2. 获取请求信息
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        String requestUrl = "";
        String requestMethod = "";
        String clientIp = "";
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            requestUrl = request.getRequestURI();
            requestMethod = request.getMethod();
            clientIp = getClientIp(request);
        }

        // 3. 构建操作日志对象
        SysOperationLog operationLog = new SysOperationLog();
        operationLog.setOperator(SecurityUtils.getUsername());
        operationLog.setModule(logAnnotation.title());
        operationLog.setBusinessType(logAnnotation.businessType());
        operationLog.setRequestMethod(requestMethod);
        operationLog.setRequestUrl(requestUrl);
        operationLog.setIpAddress(clientIp);
        operationLog.setOperationTime(LocalDateTime.now());

        // 4. 请求参数
        if (logAnnotation.saveRequestData()) {
            try {
                operationLog.setRequestParams(mapper.writeValueAsString(joinPoint.getArgs()));
            } catch (Exception e) {
                operationLog.setRequestParams("[参数序列化失败]");
            }
        }

        // 5. 执行目标方法
        Object result;
        try {
            result = joinPoint.proceed();
            long elapsed = System.currentTimeMillis() - startTime;

            operationLog.setStatus(1);
            operationLog.setElapsed((int) elapsed);

            // 响应结果
            if (logAnnotation.saveResponseData() && result != null) {
                try {
                    String responseStr = mapper.writeValueAsString(result);
                    operationLog.setResponseResult(responseStr.length() > 2000
                            ? responseStr.substring(0, 2000) + "..." : responseStr);
                } catch (Exception e) {
                    operationLog.setResponseResult("[响应序列化失败]");
                }
            }
        } catch (Exception e) {
            long elapsed = System.currentTimeMillis() - startTime;

            operationLog.setStatus(0);
            operationLog.setElapsed((int) elapsed);
            String errMsg = e.getMessage();
            operationLog.setErrorMsg(errMsg != null && errMsg.length() > 2000
                    ? errMsg.substring(0, 2000) : errMsg);

            throw e;
        } finally {
            // 6. 异步持久化（不阻塞主流程）
            try {
                operationLogService.saveOperationLog(operationLog);
            } catch (Exception ex) {
                log.error("保存操作日志失败", ex);
            }
        }

        return result;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
