package com.wuyu.system.filter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wuyu.common.utils.SecurityUtils;
import com.wuyu.system.entity.SysApiLog;
import com.wuyu.system.service.SysApiLogService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Enumeration;

/**
 * API 访问日志过滤器 —— 记录所有 /api/** 请求的访问日志
 * <p>
 * 设计决策：
 * - 跳过静态资源、Knife4j文档、初始化端点（它们有自己的日志机制）
 * - 不记录 GET 请求的 query params（避免日志膨胀）
 * - 记录 POST/PUT/DELETE 的请求体摘要
 * <p>
 * Order(HIGHEST_PRECEDENCE + 100) 确保在 Spring Security 过滤器之后执行，
 * 这样可以通过 SecurityUtils 获取已认证的用户信息。
 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 100)
public class ApiAccessLogFilter extends OncePerRequestFilter {

    private final SysApiLogService apiLogService;
    private static final ObjectMapper mapper = new ObjectMapper();

    /** 不记录日志的路径前缀 */
    private static final String[] EXCLUDE_PREFIXES = {
            "/doc.html", "/webjars", "/v3/api-docs", "/static", "/profile"
    };

    public ApiAccessLogFilter(SysApiLogService apiLogService) {
        this.apiLogService = apiLogService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String uri = request.getRequestURI();

        // 只记录 /api/ 路径
        if (!uri.startsWith("/api/")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 跳过排除的路径
        for (String prefix : EXCLUDE_PREFIXES) {
            if (uri.startsWith(prefix)) {
                filterChain.doFilter(request, response);
                return;
            }
        }

        long startTime = System.currentTimeMillis();

        // 用 ContentCachingResponseWrapper 包装以捕获响应状态码
        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);

        try {
            filterChain.doFilter(request, wrappedResponse);
        } finally {
            try {
                saveApiLog(request, wrappedResponse, startTime);
            } catch (Exception e) {
                log.error("保存API访问日志失败", e);
            }
            // 必须调用 copyBodyToResponse 否则响应体不会发送给客户端
            wrappedResponse.copyBodyToResponse();
        }
    }

    private void saveApiLog(HttpServletRequest request,
                            ContentCachingResponseWrapper response,
                            long startTime) {
        SysApiLog apiLog = new SysApiLog();
        apiLog.setRequestMethod(request.getMethod());
        apiLog.setRequestUrl(request.getRequestURI());
        apiLog.setIpAddress(getClientIp(request));
        apiLog.setResponseCode(response.getStatus());
        apiLog.setElapsed((int) (System.currentTimeMillis() - startTime));
        apiLog.setOperator(SecurityUtils.getUsername());
        apiLog.setUserAgent(request.getHeader("User-Agent"));
        apiLog.setAccessTime(LocalDateTime.now());

        // 请求参数（仅记录非 GET 请求的参数摘要）
        if (!"GET".equalsIgnoreCase(request.getMethod())) {
            apiLog.setRequestParams(buildRequestParams(request));
        }

        apiLogService.saveApiLog(apiLog);
    }

    private String buildRequestParams(HttpServletRequest request) {
        // 优先记录 query string
        String query = request.getQueryString();
        if (query != null && !query.isEmpty()) {
            return query.length() > 1000 ? query.substring(0, 1000) + "..." : query;
        }
        // 对于 JSON body，仅记录 Content-Type 和长度（避免解析 body 流的复杂性）
        String contentType = request.getContentType();
        int contentLength = request.getContentLength();
        if (contentType != null && contentLength > 0) {
            return String.format("[%s, %d bytes]", contentType, contentLength);
        }
        return null;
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
