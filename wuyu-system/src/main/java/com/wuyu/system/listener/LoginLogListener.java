package com.wuyu.system.listener;

import com.wuyu.common.base.LoginUser;
import com.wuyu.system.entity.SysLoginLog;
import com.wuyu.system.service.SysLoginLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.authentication.event.LogoutSuccessEvent;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

/**
 * 登录日志监听器 —— 监听 Spring Security 认证事件，自动记录登录/登出日志
 * <p>
 * 监听事件：
 * - AuthenticationSuccessEvent → 登录成功
 * - AuthenticationFailureBadCredentialsEvent → 密码错误
 * - 其他失败事件（账号禁用、过期等）也可扩展监听
 */
@Slf4j
@Component
public class LoginLogListener {

    private final SysLoginLogService loginLogService;

    public LoginLogListener(SysLoginLogService loginLogService) {
        this.loginLogService = loginLogService;
    }

    /**
     * 登录成功
     */
    @EventListener
    public void onLoginSuccess(AuthenticationSuccessEvent event) {
        if (!(event.getAuthentication().getPrincipal() instanceof LoginUser loginUser)) {
            return;
        }

        SysLoginLog loginLog = new SysLoginLog();
        loginLog.setUsername(loginUser.getUsername());
        loginLog.setStatus(1);
        loginLog.setMessage("登录成功");
        loginLog.setLoginTime(LocalDateTime.now());
        fillRequestInfo(loginLog);

        try {
            loginLogService.saveLoginLog(loginLog);
            log.info("登录日志: {} 登录成功 (IP: {})", loginUser.getUsername(), loginLog.getIpAddress());
        } catch (Exception e) {
            log.error("保存登录日志失败", e);
        }
    }

    /**
     * 登录失败（密码错误）
     */
    @EventListener
    public void onLoginFailure(AuthenticationFailureBadCredentialsEvent event) {
        SysLoginLog loginLog = new SysLoginLog();
        loginLog.setUsername((String) event.getAuthentication().getPrincipal());
        loginLog.setStatus(0);
        loginLog.setMessage("密码错误");
        loginLog.setLoginTime(LocalDateTime.now());
        fillRequestInfo(loginLog);

        try {
            loginLogService.saveLoginLog(loginLog);
            log.info("登录日志: {} 登录失败 (IP: {})", loginLog.getUsername(), loginLog.getIpAddress());
        } catch (Exception e) {
            log.error("保存登录日志失败", e);
        }
    }

    private void fillRequestInfo(SysLoginLog loginLog) {
        try {
            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                loginLog.setIpAddress(getClientIp(request));
                loginLog.setUserAgent(request.getHeader("User-Agent"));
            }
        } catch (Exception ignored) {
            // 非 Web 环境忽略
        }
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
