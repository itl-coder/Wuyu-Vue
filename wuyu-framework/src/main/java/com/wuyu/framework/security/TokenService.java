package com.wuyu.framework.security;

import com.wuyu.common.base.LoginUser;
import com.wuyu.common.utils.JwtUtil;
import com.wuyu.framework.redis.RedisCache;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Token 服务 — JWT 生成 + Redis 缓存协调
 *
 * <h3>职责</h3>
 * <ol>
 *   <li>登录时：生成 loginUserKey → 存入 Redis → 签发 JWT</li>
 *   <li>请求时：解析 JWT 获取 loginUserKey → 从 Redis 获取 LoginUser</li>
 *   <li>登出时：删除 Redis 会话</li>
 * </ol>
 */
@Slf4j
@Service
public class TokenService {

    private final RedisCache redisCache;

    public TokenService(RedisCache redisCache) {
        this.redisCache = redisCache;
    }

    /**
     * 登录 — 创建会话
     * <ol>
     *   <li>生成唯一 loginUserKey（UUID）</li>
     *   <li>设置 LoginUser 的会话字段</li>
     *   <li>存入 Redis（TTL = JWT 有效期）</li>
     *   <li>签发 JWT（仅含 userId + loginUserKey）</li>
     * </ol>
     *
     * @param loginUser 已构建完整的 LoginUser（含角色/权限）
     * @return JWT Token 字符串
     */
    public String createToken(LoginUser loginUser) {
        // 1. 生成会话ID
        String loginUserKey = UUID.randomUUID().toString().replace("-", "");

        // 2. 设置会话字段
        long now = System.currentTimeMillis();
        long expireTime = now + JwtUtil.getExpireTime();
        loginUser.setLoginUserKey(loginUserKey);
        loginUser.setLoginTime(now);
        loginUser.setExpireTime(expireTime);

        // 3. 存入 Redis
        redisCache.setLoginUser(loginUser);

        // 4. 签发 JWT（最小负载：仅 userId + loginUserKey）
        String token = JwtUtil.generateToken(loginUser.getUserId());
        // 注意：generateToken 内部会生成新的 UUID，
        // 这里需要重写 JWT 中的 loginUserKey 为我们手动生成的
        // → 使用重载方法
        return JwtUtil.generateTokenWithKey(loginUser.getUserId(), loginUserKey);
    }

    /**
     * 请求 — 从 JWT 获取 LoginUser
     *
     * @param token JWT Token
     * @return LoginUser（含完整角色/权限），如果会话过期返回 null
     */
    public LoginUser getLoginUser(String token) {
        // 1. 解析 JWT 获取 loginUserKey
        String loginUserKey = JwtUtil.getLoginUserKey(token);
        if (loginUserKey == null) {
            return null;
        }

        // 2. 从 Redis 获取完整 LoginUser
        LoginUser loginUser = redisCache.getLoginUser(loginUserKey);
        if (loginUser == null) {
            log.debug("[Token] 会话已过期: loginUserKey={}", loginUserKey);
            return null;
        }

        return loginUser;
    }

    /**
     * 刷新 Token（延长会话）
     */
    public void refreshToken(LoginUser loginUser) {
        long expireTime = System.currentTimeMillis() + JwtUtil.getExpireTime();
        loginUser.setExpireTime(expireTime);
        redisCache.setLoginUser(loginUser);
    }

    /**
     * 登出 — 删除当前会话
     */
    public void logout(String loginUserKey) {
        redisCache.deleteLoginUser(loginUserKey);
        log.info("[Token] 用户登出: loginUserKey={}", loginUserKey);
    }
}
