package com.wuyu.common.base;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 登录用户信息 — Spring Security UserDetails 实现
 *
 * <h3>架构定位（JWT + Redis 模式）</h3>
 * <ul>
 *   <li>JWT 仅存 {@code userId} + {@code loginUserKey}（UUID），体积最小化</li>
 *   <li>Redis 存完整 LoginUser（角色、权限、用户信息），key = {@code login_tokens:uuid}</li>
 *   <li>每次请求从 Redis 加载，变更权限后删除 key 即可强制生效</li>
 * </ul>
 *
 * <h3>序列化</h3>
 * <ul>
 *   <li>存入 Redis 时使用 Fastjson2 序列化</li>
 *   <li>{@code @JsonIgnore} 在 password 上防止泄露</li>
 *   <li>{@code authorities} 标记 transient，从 permissions 实时构建</li>
 * </ul>
 */
@Data
@NoArgsConstructor
public class LoginUser implements UserDetails {

    private static final long serialVersionUID = 1L;

    // ==================== 基础信息 ====================

    /** 用户ID */
    private Long userId;

    /** 用户名（登录用） */
    private String username;

    /** 密码（BCrypt加密） */
    @JsonIgnore
    private String password;

    /** 昵称 */
    private String nickname;

    /** 头像URL */
    private String avatar;

    /** 账号是否启用 */
    private boolean enabled;

    // ==================== 权限信息 ====================

    /** 角色Key列表（如 ["admin", "user"]） */
    private Set<String> roles;

    /** 权限字符串列表（如 ["system:user:list", "system:user:add"]） */
    private Set<String> permissions;

    // ==================== 会话信息（Redis模式新增） ====================

    /**
     * 登录会话唯一标识（UUID）
     * <p>
     * JWT 中仅存储此 key + userId，完整信息从 Redis 获取。
     * Redis key = "login_tokens:" + loginUserKey
     */
    private String loginUserKey;

    /** 登录时间戳 (ms) */
    private Long loginTime;

    /** 会话过期时间戳 (ms)，与 Redis TTL 一致 */
    private Long expireTime;

    // ==================== UserDetails 实现 ====================

    /**
     * 权限集合 — 角色 + 权限 合并为 GrantedAuthority 列表
     * <p>
     * 角色加 ROLE_ 前缀（Spring Security 约定），权限保持原样。
     * 每次调用实时构建，不缓存字段（因为 Redis 序列化时 authorities 不持久化）。
     */
    @Override
    @JsonIgnore
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<GrantedAuthority> authorities = permissions.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());
        if (roles != null) {
            roles.forEach(role ->
                    authorities.add(new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
            );
        }
        return authorities;
    }

    @Override
    @JsonIgnore
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    @JsonIgnore
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    @JsonIgnore
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    @JsonIgnore
    public boolean isEnabled() {
        return this.enabled;
    }

    // ==================== 便捷方法 ====================

    /** 是否为超级管理员 */
    @JsonIgnore
    public boolean isAdmin() {
        return roles != null && roles.contains("admin");
    }
}
