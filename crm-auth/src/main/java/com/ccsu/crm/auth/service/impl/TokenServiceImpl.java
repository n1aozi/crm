package com.ccsu.crm.auth.service.impl;

import com.ccsu.crm.auth.service.TokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * @author hellowolrd  2026/06/18 17:20
 * @description: Token管理服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TokenServiceImpl implements TokenService {

    private final RedisTemplate<String, Object> redisTemplate;

    private static final String REFRESH_TOKEN_PREFIX = "refresh:token:";
    private static final String TOKEN_BLACKLIST_PREFIX = "token:blacklist:";

    @Override
    public void storeRefreshToken(Long userId, String refreshToken) {
        String key = REFRESH_TOKEN_PREFIX + userId;
        // refreshToken有效期7天
        long expireSeconds = 7 * 24 * 60 * 60L;
        redisTemplate.opsForValue().set(key, refreshToken, expireSeconds, TimeUnit.SECONDS);
        log.info("存储refreshToken到Redis，userId={}", userId);
    }

    @Override
    public boolean validateRefreshToken(Long userId, String refreshToken) {
        String key = REFRESH_TOKEN_PREFIX + userId;
        String storedToken = (String) redisTemplate.opsForValue().get(key);

        if (storedToken == null) {
            log.warn("Redis中未找到refreshToken，userId={}", userId);
            return false;
        }

        boolean valid = storedToken.equals(refreshToken);
        if (!valid) {
            log.warn("refreshToken不匹配，userId={}", userId);
        }

        return valid;
    }

    @Override
    public void deleteRefreshToken(Long userId) {
        String key = REFRESH_TOKEN_PREFIX + userId;
        redisTemplate.delete(key);
        log.info("删除Redis中的refreshToken，userId={}", userId);
    }

    @Override
    public void addToBlacklist(String accessToken, long expireSeconds) {
        String key = TOKEN_BLACKLIST_PREFIX + accessToken;
        redisTemplate.opsForValue().set(key, "1", expireSeconds, TimeUnit.SECONDS);
        log.info("Token加入黑名单，expireSeconds={}", expireSeconds);
    }

    @Override
    public boolean isBlacklisted(String accessToken) {
        String key = TOKEN_BLACKLIST_PREFIX + accessToken;
        Boolean exists = redisTemplate.hasKey(key);
        return Boolean.TRUE.equals(exists);
    }
}
