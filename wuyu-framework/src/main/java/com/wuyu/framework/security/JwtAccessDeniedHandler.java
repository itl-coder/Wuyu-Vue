package com.wuyu.framework.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wuyu.common.result.R;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 权限拒绝处理器 —— 已登录但无权限时触发
 * <p>
 * 返回403 JSON，与401的区别：
 * - 401：未登录/Token过期 → 引导跳转登录页
 * - 403：已登录但无此操作权限 → 提示"无权限"
 */
@Component
public class JwtAccessDeniedHandler implements AccessDeniedHandler {

    @Override
    public void handle(HttpServletRequest request,
                        HttpServletResponse response,
                        AccessDeniedException accessDeniedException) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        R<Void> result = R.forbidden("无此操作权限");
        String json = new ObjectMapper().writeValueAsString(result);
        response.getWriter().write(json);
    }
}
