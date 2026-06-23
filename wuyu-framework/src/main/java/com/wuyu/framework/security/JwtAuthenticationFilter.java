package com.wuyu.framework.security;

import com.wuyu.common.base.LoginUser;
import com.wuyu.common.constant.Constants;
import com.wuyu.common.utils.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT 认证过滤器 — JWT + Redis 架构
 *
 * <h3>认证流程（每个请求执行一次）</h3>
 * <ol>
 *   <li>从请求头获取 JWT Token</li>
 *   <li>验证 JWT 签名和过期时间</li>
 *   <li>解析 loginUserKey</li>
 *   <li>从 Redis 获取完整 LoginUser（角色/权限/用户信息）</li>
 *   <li>构建 Authentication 放入 SecurityContext</li>
 * </ol>
 *
 * <h3>为什么不查数据库？</h3>
 * <p>
 * Redis 代替了数据库查询。LoginUser 在登录时已构建好并缓存，
 * 包含所有角色和权限信息。每次请求仅一次 Redis GET 操作（~1ms），
 * 远快于数据库 3 表 JOIN 查询（~10-50ms）。
 *
 * <h3>权限实时生效</h3>
 * <p>
 * 管理员修改用户角色/权限 → 删除 Redis key → 该用户下次请求时
 * getLoginUser 返回 null → 认证失败 → 前端引导重新登录。
 * 无需等 Token 过期，即时生效。
 */
@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final TokenService tokenService;

    public JwtAuthenticationFilter(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                     HttpServletResponse response,
                                     FilterChain filterChain) throws ServletException, IOException {
        // 1. 从请求头获取 Token
        String token = extractToken(request);

        if (token != null && JwtUtil.validateToken(token)) {
            // 2. 从 Redis 获取完整 LoginUser（含角色+权限）
            LoginUser loginUser = tokenService.getLoginUser(token);

            if (loginUser != null) {
                // 3. 构建 Authentication 对象
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                loginUser, null, loginUser.getAuthorities());
                authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request));

                // 4. 放入 SecurityContext
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } else {
                log.debug("[JWT] Redis 会话已过期或已被强制下线: token={}",
                        token.substring(0, Math.min(20, token.length())) + "...");
            }
        }

        // 5. 继续过滤器链
        filterChain.doFilter(request, response);
    }

    /**
     * 从请求头提取 Token
     * Header 格式：Authorization: Bearer eyJhbGciOi...
     */
    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader(Constants.TOKEN_HEADER);
        if (header != null && header.startsWith(Constants.TOKEN_PREFIX)) {
            return header.substring(Constants.TOKEN_PREFIX.length());
        }
        return null;
    }
}
