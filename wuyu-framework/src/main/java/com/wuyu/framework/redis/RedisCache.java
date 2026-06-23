package com.wuyu.framework.redis;

import com.wuyu.common.base.LoginUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Collection;
import java.util.Set;

/**
 * Redis 缓存服务 — LoginUser 会话管理
 *
 * <h3>Key 设计</h3>
 * <pre>
 * login_tokens:{loginUserKey}  →  LoginUser (JSON)    TTL=24h
 * login_users:{userId}          →  Set&lt;loginUserKey&gt;  (该用户的所有会话)
 * </pre>
 *
 * <h3>为什么需要 login_users:{userId} 集合？</h3>
 * <p>
 * 一个用户可能多设备登录，每个设备有自己的 loginUserKey。
 * 当需要强制下线某个用户（禁用/删除/修改权限）时，
 * 通过 userId → 找到所有 loginUserKey → 逐个删除。
 */
@Slf4j
@Component
public class RedisCache {

    private static final String TOKEN_PREFIX = "login_tokens:";
    private static final String USER_SESSIONS_PREFIX = "login_users:";

    private final RedisTemplate<String, Object> redisTemplate;
    private final RedisTemplate<String, LoginUser> loginUserRedisTemplate;

    public RedisCache(RedisTemplate<String, Object> redisTemplate,
                      RedisTemplate<String, LoginUser> loginUserRedisTemplate) {
        this.redisTemplate = redisTemplate;
        this.loginUserRedisTemplate = loginUserRedisTemplate;
    }

    // ==================== LoginUser 存储 ====================

    /**
     * 缓存 LoginUser，设置 TTL
     */
    public void setLoginUser(LoginUser loginUser) {
        String tokenKey = tokenKey(loginUser.getLoginUserKey());
        String userKey = userSessionsKey(loginUser.getUserId());

        long ttlMillis = loginUser.getExpireTime() != null
                ? loginUser.getExpireTime() - System.currentTimeMillis()
                : 24 * 60 * 60 * 1000L;
        long ttlSeconds = Math.max(1, ttlMillis / 1000);

        // 1. 写入 LoginUser（SET key value EX seconds，兼容所有 Redis 版本）
        loginUserRedisTemplate.opsForValue().set(tokenKey, loginUser, Duration.ofSeconds(ttlSeconds));

        // 2. 记录该用户的会话
        redisTemplate.opsForSet().add(userKey, loginUser.getLoginUserKey());
        redisTemplate.expire(userKey, Duration.ofSeconds(ttlSeconds));

        log.debug("[Redis] 写入 LoginUser: userId={}, key={}, ttl={}s",
                loginUser.getUserId(), loginUser.getLoginUserKey(), ttlSeconds);
    }

    /**
     * 根据 loginUserKey 获取 LoginUser
     */
    public LoginUser getLoginUser(String loginUserKey) {
        String key = tokenKey(loginUserKey);
        return loginUserRedisTemplate.opsForValue().get(key);
    }

    /**
     * 刷新 Token 过期时间（保持活跃会话不过期）
     */
    public void refreshToken(String loginUserKey, long ttlMillis) {
        String key = tokenKey(loginUserKey);
        redisTemplate.expire(key, Duration.ofSeconds(Math.max(1, ttlMillis / 1000)));
    }

    /**
     * 删除单个会话
     */
    public void deleteLoginUser(String loginUserKey) {
        LoginUser loginUser = getLoginUser(loginUserKey);
        if (loginUser != null) {
            String userKey = userSessionsKey(loginUser.getUserId());
            redisTemplate.opsForSet().remove(userKey, loginUserKey);
        }
        redisTemplate.delete(tokenKey(loginUserKey));
        log.info("[Redis] 删除会话: loginUserKey={}", loginUserKey);
    }

    // ==================== 用户级操作 ====================

    /**
     * 强制下线某个用户的所有设备
     * <p>
     * 使用场景：禁用用户、删除用户、修改角色/权限
     */
    public void deleteUserSessions(Long userId) {
        String userKey = userSessionsKey(userId);
        Set<Object> keys = redisTemplate.opsForSet().members(userKey);
        if (keys != null && !keys.isEmpty()) {
            for (Object k : keys) {
                redisTemplate.delete(tokenKey(k.toString()));
            }
        }
        redisTemplate.delete(userKey);
        log.info("[Redis] 强制下线用户: userId={}, 删除 {} 个会话", userId, keys != null ? keys.size() : 0);
    }

    /**
     * 获取某用户的所有在线会话数
     */
    public long getUserSessionCount(Long userId) {
        String userKey = userSessionsKey(userId);
        Long size = redisTemplate.opsForSet().size(userKey);
        return size != null ? size : 0;
    }

    // ==================== Key 工具方法 ====================

    private static String tokenKey(String loginUserKey) {
        return TOKEN_PREFIX + loginUserKey;
    }

    private static String userSessionsKey(Long userId) {
        return USER_SESSIONS_PREFIX + userId;
    }
}
