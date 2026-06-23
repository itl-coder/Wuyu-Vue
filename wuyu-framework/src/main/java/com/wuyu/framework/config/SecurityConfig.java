package com.wuyu.framework.config;

import com.wuyu.framework.security.JwtAccessDeniedHandler;
import com.wuyu.framework.security.JwtAuthenticationEntryPoint;
import com.wuyu.framework.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security 核心配置 — Security 6.0 / Spring Boot 3.3.x
 *
 * <h3>当前架构（Spring Boot 3.3.7 / Security 6.x）</h3>
 * <ul>
 *   <li>Lambda DSL — Security 5.7 引入，6.0 成为标准</li>
 *   <li>{@code requestMatchers("/path")} — 6.0 的 URL 匹配方法</li>
 *   <li>{@code @EnableMethodSecurity} — 替代已移除的 {@code @EnableGlobalMethodSecurity}</li>
 *   <li>{@code AuthenticationManager} 显式声明为 Bean（Security 6.0 宣称自动暴露但并非所有子版本都生效）</li>
 *   <li>Servlet API: {@code jakarta.servlet.*}</li>
 * </ul>
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final JwtAccessDeniedHandler jwtAccessDeniedHandler;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter,
                          JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint,
                          JwtAccessDeniedHandler jwtAccessDeniedHandler) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.jwtAuthenticationEntryPoint = jwtAuthenticationEntryPoint;
        this.jwtAccessDeniedHandler = jwtAccessDeniedHandler;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        // CSRF
        http.csrf(csrf -> csrf.disable());

        // 无状态会话（JWT 认证）
        http.sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        // 请求权限配置 — Security 6.0 Lambda DSL
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/login").permitAll()
                .requestMatchers("/api/init/**").permitAll()
                .requestMatchers("/api/system/configs/key/**").permitAll()
                .requestMatchers("/doc.html", "/webjars/**", "/v3/api-docs/**").permitAll()
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers("/static/**", "/profile/**").permitAll()
                .anyRequest().authenticated()
        );

        // 异常处理
        http.exceptionHandling(ex -> ex
                .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                .accessDeniedHandler(jwtAccessDeniedHandler));

        // JWT 过滤器
        http.addFilterBefore(jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * AuthenticationManager — Security 6.0 官方承诺自动暴露为 Bean，
     * 但实际运行时部分版本（如 6.3.x）在手动配置 SecurityFilterChain 时
     * 不会自动暴露，导致 AuthController 注入失败。因此显式声明。
     */
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }
}
