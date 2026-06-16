package com.ccsu.crm.auth.interceptor;

import com.ccsu.crm.auth.util.JwtUtil;
import com.ccsu.crm.common.exception.UnauthorizedException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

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
        // 获取Token
        String token = getToken(request);
        if (!StringUtils.hasText(token)) {
            throw new UnauthorizedException("未提供认证令牌");
        }

        // 验证Token
        if (!jwtUtil.validateToken(token)) {
            throw new UnauthorizedException("认证令牌无效或已过期");
        }

        // 解析用户信息
        Long userId = jwtUtil.getUserIdFromToken(token);
        String username = jwtUtil.getUsernameFromToken(token);
        List<String> roles = jwtUtil.getRolesFromToken(token);
        List<String> permissions = jwtUtil.getPermissionsFromToken(token);

        // 设置请求属性
        request.setAttribute("userId", userId);
        request.setAttribute("username", username);
        request.setAttribute("roles", roles);
        request.setAttribute("permissions", permissions);

        log.debug("用户 {} 认证成功", username);
        return true;
    }

    /**
     * 从请求头获取Token
     */
    private String getToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
