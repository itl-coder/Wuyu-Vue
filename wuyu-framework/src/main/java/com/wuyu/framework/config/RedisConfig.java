package com.wuyu.framework.config;

import com.wuyu.common.base.LoginUser;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Redis 配置 — Fastjson2 序列化
 * <p>
 * Key: String 序列化
 * Value: Fastjson2 JSON 序列化（LoginUser 直接序列化为 JSON 存入 Redis）
 */
@Configuration
public class RedisConfig {

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);

        // Key 使用 String 序列化
        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        template.setKeySerializer(stringSerializer);
        template.setHashKeySerializer(stringSerializer);

        // Value 使用 Fastjson2 序列化
        Fastjson2RedisSerializer<Object> fastjsonSerializer = new Fastjson2RedisSerializer<>(Object.class);
        template.setValueSerializer(fastjsonSerializer);
        template.setHashValueSerializer(fastjsonSerializer);

        template.afterPropertiesSet();
        return template;
    }

    /**
     * LoginUser 专用 RedisTemplate — 使用强类型序列化器
     * <p>
     * 与 {@link #redisTemplate} 的区别：
     * Value 序列化器指定 {@code LoginUser.class}，反序列化时直接返回 LoginUser 实例，
     * 而非 {@code JSONObject}，避免 {@code instanceof LoginUser} 检查失败。
     */
    @Bean
    public RedisTemplate<String, LoginUser> loginUserRedisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, LoginUser> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new Fastjson2RedisSerializer<>(LoginUser.class));
        template.setHashValueSerializer(new Fastjson2RedisSerializer<>(LoginUser.class));
        template.afterPropertiesSet();
        return template;
    }

    /**
     * Fastjson2 Redis 序列化器
     */
    static class Fastjson2RedisSerializer<T> implements RedisSerializer<T> {

        private final Class<T> clazz;

        Fastjson2RedisSerializer(Class<T> clazz) {
            this.clazz = clazz;
        }

        @Override
        public byte[] serialize(T t) {
            if (t == null) return new byte[0];
            return com.alibaba.fastjson2.JSON.toJSONBytes(t);
        }

        @Override
        public T deserialize(byte[] bytes) {
            if (bytes == null || bytes.length == 0) return null;
            return com.alibaba.fastjson2.JSON.parseObject(bytes, clazz);
        }
    }
}
