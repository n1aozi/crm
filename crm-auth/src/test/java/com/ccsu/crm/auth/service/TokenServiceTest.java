package com.ccsu.crm.auth.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author hellowolrd  2026/06/18 17:16
 * @description: TokenService单元测试
 */
@SpringBootTest
class TokenServiceTest {

    @Autowired
    private TokenService tokenService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final Long TEST_USER_ID = 1L;
    private static final String TEST_REFRESH_TOKEN = "test-refresh-token-123";
    private static final String TEST_ACCESS_TOKEN = "test-access-token-456";

    @BeforeEach
    void setUp() {
        // 清理测试数据
        redisTemplate.delete("refresh:token:" + TEST_USER_ID);
        redisTemplate.delete("token:blacklist:" + TEST_ACCESS_TOKEN);
    }

    @Test
    void shouldStoreRefreshTokenInRedis() {
        // Given
        Long userId = TEST_USER_ID;
        String refreshToken = TEST_REFRESH_TOKEN;

        // When
        tokenService.storeRefreshToken(userId, refreshToken);

        // Then
        String stored = (String) redisTemplate.opsForValue().get("refresh:token:" + userId);
        assertThat(stored).isEqualTo(refreshToken);
    }

    @Test
    void shouldValidateRefreshTokenFromRedis() {
        // Given
        Long userId = TEST_USER_ID;
        String refreshToken = TEST_REFRESH_TOKEN;
        tokenService.storeRefreshToken(userId, refreshToken);

        // When
        boolean valid = tokenService.validateRefreshToken(userId, refreshToken);

        // Then
        assertThat(valid).isTrue();
    }

    @Test
    void shouldReturnFalseWhenRefreshTokenNotMatch() {
        // Given
        Long userId = TEST_USER_ID;
        String refreshToken = TEST_REFRESH_TOKEN;
        String wrongToken = "wrong-token";
        tokenService.storeRefreshToken(userId, refreshToken);

        // When
        boolean valid = tokenService.validateRefreshToken(userId, wrongToken);

        // Then
        assertThat(valid).isFalse();
    }

    @Test
    void shouldDeleteRefreshToken() {
        // Given
        Long userId = TEST_USER_ID;
        String refreshToken = TEST_REFRESH_TOKEN;
        tokenService.storeRefreshToken(userId, refreshToken);

        // When
        tokenService.deleteRefreshToken(userId);

        // Then
        String stored = (String) redisTemplate.opsForValue().get("refresh:token:" + userId);
        assertThat(stored).isNull();
    }

    @Test
    void shouldAddTokenToBlacklist() {
        // Given
        String accessToken = TEST_ACCESS_TOKEN;
        long expireSeconds = 3600L;

        // When
        tokenService.addToBlacklist(accessToken, expireSeconds);

        // Then
        Boolean isBlacklisted = redisTemplate.hasKey("token:blacklist:" + accessToken);
        assertThat(isBlacklisted).isTrue();
    }

    @Test
    void shouldCheckTokenIsBlacklisted() {
        // Given
        String accessToken = TEST_ACCESS_TOKEN;
        long expireSeconds = 3600L;
        tokenService.addToBlacklist(accessToken, expireSeconds);

        // When
        boolean blacklisted = tokenService.isBlacklisted(accessToken);

        // Then
        assertThat(blacklisted).isTrue();
    }

    @Test
    void shouldReturnFalseWhenTokenNotInBlacklist() {
        // Given
        String accessToken = TEST_ACCESS_TOKEN;

        // When
        boolean blacklisted = tokenService.isBlacklisted(accessToken);

        // Then
        assertThat(blacklisted).isFalse();
    }
}
