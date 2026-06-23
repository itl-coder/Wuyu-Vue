package com.wuyu.common.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Date;
import java.util.UUID;

/**
 * JWT 工具类 — 仅存最小用户标识
 *
 * <h3>架构定位（JWT + Redis 模式）</h3>
 * <p>
 * JWT 不再存储角色/权限等敏感大量数据，仅存：
 * <ul>
 *   <li>{@code userId} — 用户ID</li>
 *   <li>{@code loginUserKey} — 会话唯一标识（UUID）</li>
 * </ul>
 * 完整 LoginUser（含角色/权限/用户信息）存储在 Redis 中，key = login_tokens:{loginUserKey}。
 *
 * <h3>设计决策</h3>
 * <ul>
 *   <li>JWT 体积极小（~150 bytes），减少网络开销</li>
 *   <li>权限变更 → 删除 Redis key 即生效，无需等 Token 过期</li>
 *   <li>用户禁用 → 删 Redis key 即强制下线</li>
 *   <li>密钥硬编码仅用于学习环境，生产环境应从配置中心读取</li>
 * </ul>
 */
public class JwtUtil {

    /** JWT签名密钥（生产环境必须使用外部配置 + 足够长度） */
    private static final String SECRET = "WuyuFramework2026SecretKeyForJWT@Learning!";

    /** Token有效期（毫秒）：24小时 */
    private static final long EXPIRE_TIME = 24 * 60 * 60 * 1000L;

    /** Token签发者 */
    private static final String ISSUER = "wuyu-framework";

    // ==================== 生成Token ====================

    /**
     * 生成 JWT Token（最小负载）
     *
     * @param userId 用户ID
     * @return JWT Token 字符串，loginUserKey 自动生成
     */
    public static String generateToken(Long userId) {
        String loginUserKey = UUID.randomUUID().toString().replace("-", "");

        Date now = new Date();
        Date expiration = new Date(now.getTime() + EXPIRE_TIME);

        return Jwts.builder()
                .claim("userId", userId)
                .claim("loginUserKey", loginUserKey)
                .setIssuer(ISSUER)
                .setIssuedAt(now)
                .setExpiration(expiration)
                .signWith(SignatureAlgorithm.HS256, SECRET)
                .compact();
    }

    /**
     * 生成 JWT Token（使用指定的 loginUserKey）
     * <p>
     * 由 TokenService 在创建会话时调用，确保 Redis key 和 JWT 中的 key 一致。
     */
    public static String generateTokenWithKey(Long userId, String loginUserKey) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + EXPIRE_TIME);

        return Jwts.builder()
                .claim("userId", userId)
                .claim("loginUserKey", loginUserKey)
                .setIssuer(ISSUER)
                .setIssuedAt(now)
                .setExpiration(expiration)
                .signWith(SignatureAlgorithm.HS256, SECRET)
                .compact();
    }

    // ==================== 解析Token ====================

    /**
     * 从Token中获取Claims
     */
    public static Claims getClaims(String token) {
        try {
            return Jwts.parser()
                    .setSigningKey(SECRET)
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 从Token中获取用户ID
     */
    public static Long getUserId(String token) {
        Claims claims = getClaims(token);
        if (claims == null) return null;
        return claims.get("userId", Long.class);
    }

    /**
     * 从Token中获取登录会话Key（用于查找Redis中的LoginUser）
     */
    public static String getLoginUserKey(String token) {
        Claims claims = getClaims(token);
        if (claims == null) return null;
        return claims.get("loginUserKey", String.class);
    }

    /**
     * 从Token中获取用户名（向后兼容，返回null — 用户名从Redis获取）
     *
     * @deprecated 用户名不再编码在JWT中，请从Redis的LoginUser获取
     */
    @Deprecated
    public static String getUsername(String token) {
        Claims claims = getClaims(token);
        if (claims == null) return null;
        return claims.get("username", String.class);
    }

    /**
     * 从Token中获取角色列表（向后兼容，返回空 — 角色从Redis获取）
     *
     * @deprecated 角色不再编码在JWT中，请从Redis的LoginUser获取
     */
    @Deprecated
    public static java.util.Set<String> getRoles(String token) {
        return java.util.Collections.emptySet();
    }

    /**
     * 从Token中获取权限列表（向后兼容，返回空 — 权限从Redis获取）
     *
     * @deprecated 权限不再编码在JWT中，请从Redis的LoginUser获取
     */
    @Deprecated
    public static java.util.Set<String> getPermissions(String token) {
        return java.util.Collections.emptySet();
    }

    // ==================== 验证Token ====================

    /**
     * 验证Token是否有效（只验证签名和过期时间，不查Redis）
     */
    public static boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .setSigningKey(SECRET)
                    .parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Token是否即将过期
     */
    public static boolean isTokenExpiringSoon(String token, int minutesBefore) {
        Claims claims = getClaims(token);
        if (claims == null) return true;
        Date expiration = claims.getExpiration();
        long remaining = expiration.getTime() - System.currentTimeMillis();
        return remaining < (long) minutesBefore * 60 * 1000;
    }

    /** Token有效期（供Redis TTL设置使用） */
    public static long getExpireTime() {
        return EXPIRE_TIME;
    }
}
