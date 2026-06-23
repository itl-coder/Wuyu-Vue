package com.wuyu.framework.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wuyu.common.result.R;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 未认证处理器 —— 当用户未登录或Token过期时触发
 * <p>
 * 返回401 JSON，而非Spring Security默认的重定向到/login页面
 * 这是前后端分离架构的标配：前端根据code=401判断跳转逻辑
 */
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request,
                          HttpServletResponse response,
                          AuthenticationException authException) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        R<Void> result = R.unauthorized("请先登录");
        String json = new ObjectMapper().writeValueAsString(result);
        response.getWriter().write(json);
    }
}
