package com.ccsu.crm.auth.interceptor;

import com.ccsu.crm.auth.util.JwtUtil;
import com.ccsu.crm.common.exception.UnauthorizedException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;
import java.util.List;

/**
 * @author hellowolrd  2026/06/16 10:30
 * @description: 认证拦截器，验证JWT Token并解析用户信息
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 优先检查网关已经验证过的用户信息（通过X-User-Id头）
        String userIdHeader = request.getHeader("X-User-Id");
        if (StringUtils.hasText(userIdHeader)) {
            try {
                Long userId = Long.parseLong(userIdHeader);
                String username = request.getHeader("X-Username");
                String rolesStr = request.getHeader("X-User-Roles");
                String permissionsStr = request.getHeader("X-User-Permissions");

                List<String> roles = rolesStr != null ? Arrays.asList(rolesStr.split(",")) : List.of();
                List<String> permissions = permissionsStr != null ? Arrays.asList(permissionsStr.split(",")) : List.of();

                request.setAttribute("userId", userId);
                request.setAttribute("username", username);
                request.setAttribute("roles", roles);
                request.setAttribute("permissions", permissions);

                log.debug("通过网关传递的用户信息认证成功，userId={}, username={}", userId, username);
                return true;
            } catch (NumberFormatException e) {
                log.warn("X-User-Id格式不正确: {}", userIdHeader);
            }
        }

        // 如果没有网关传递的信息，尝试从Cookie或Authorization头获取Token进行验证
        String token = getToken(request);
        if (!StringUtils.hasText(token)) {
            throw new UnauthorizedException("未提供认证令牌");
        }

        if (!jwtUtil.validateToken(token)) {
            throw new UnauthorizedException("认证令牌无效或已过期");
        }

        Long userId = jwtUtil.getUserIdFromToken(token);
        String username = jwtUtil.getUsernameFromToken(token);
        List<String> roles = jwtUtil.getRolesFromToken(token);
        List<String> permissions = jwtUtil.getPermissionsFromToken(token);

        request.setAttribute("userId", userId);
        request.setAttribute("username", username);
        request.setAttribute("roles", roles);
        request.setAttribute("permissions", permissions);

        log.debug("用户 {} 认证成功", username);
        return true;
    }

    /**
     * 从Cookie或Authorization头获取Token
     */
    private String getToken(HttpServletRequest request) {
        // 优先从Cookie获取
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("access_token".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }

        // 兼容Authorization头
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
