package com.ccsu.crm.auth.util;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author hellowolrd  2026/06/18 17:25
 * @description: CookieUtil单元测试
 */
class CookieUtilTest {

    @Test
    void shouldCreateHttpOnlyCookie() {
        // Given
        String name = "access_token";
        String value = "token-123";
        int maxAge = 3600;

        // When
        Cookie cookie = CookieUtil.createHttpOnlyCookie(name, value, maxAge);

        // Then
        assertThat(cookie).isNotNull();
        assertThat(cookie.getName()).isEqualTo(name);
        assertThat(cookie.getValue()).isEqualTo(value);
        assertThat(cookie.getMaxAge()).isEqualTo(maxAge);
        assertThat(cookie.isHttpOnly()).isTrue();
        assertThat(cookie.getSecure()).isTrue();
        assertThat(cookie.getPath()).isEqualTo("/");
    }

    @Test
    void shouldCreateRefreshTokenCookie() {
        // Given
        String name = "refresh_token";
        String value = "refresh-token-456";
        int maxAge = 604800; // 7天

        // When
        Cookie cookie = CookieUtil.createHttpOnlyCookie(name, value, maxAge);

        // Then
        assertThat(cookie).isNotNull();
        assertThat(cookie.getName()).isEqualTo(name);
        assertThat(cookie.getValue()).isEqualTo(value);
        assertThat(cookie.getMaxAge()).isEqualTo(maxAge);
        assertThat(cookie.isHttpOnly()).isTrue();
        assertThat(cookie.getSecure()).isTrue();
    }

    @Test
    void shouldCreateClearCookie() {
        // Given
        String name = "access_token";

        // When
        Cookie cookie = CookieUtil.createClearCookie(name);

        // Then
        assertThat(cookie).isNotNull();
        assertThat(cookie.getName()).isEqualTo(name);
        assertThat(cookie.getValue()).isNull();
        assertThat(cookie.getMaxAge()).isEqualTo(0);
        assertThat(cookie.isHttpOnly()).isTrue();
        assertThat(cookie.getSecure()).isTrue();
        assertThat(cookie.getPath()).isEqualTo("/");
    }
}
