package com.ccsu.crm.gateway.service;

import com.ccsu.crm.common.service.TokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

/**
 * @author hellowolrd  2026/06/18 17:50
 * @description: Gateway Token服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GatewayTokenService implements TokenService {

    private final RedisTemplate<String, Object> redisTemplate;

    private static final String TOKEN_BLACKLIST_PREFIX = "token:blacklist:";

    @Override
    public boolean isBlacklisted(String accessToken) {
        String key = TOKEN_BLACKLIST_PREFIX + accessToken;
        Boolean exists = redisTemplate.hasKey(key);
        return Boolean.TRUE.equals(exists);
    }
}
