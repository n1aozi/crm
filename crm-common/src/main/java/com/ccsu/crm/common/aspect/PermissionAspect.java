/**
 * @author hellowolrd  2026-06-23 10:30
 * @description: 权限切面，拦截带@RequiresPermission注解的方法并验证权限
 */
package com.ccsu.crm.common.aspect;

import com.ccsu.crm.common.annotation.RequiresPermission;
import com.ccsu.crm.common.exception.ForbiddenException;
import com.ccsu.crm.common.exception.UnauthorizedException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Slf4j
@Aspect
@Component
public class PermissionAspect {

    @Before("@annotation(com.ccsu.crm.common.annotation.RequiresPermission)")
    public void checkPermission(JoinPoint joinPoint) {
        // 获取方法上的注解
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        RequiresPermission annotation = method.getAnnotation(RequiresPermission.class);

        if (annotation == null) {
            return;
        }

        String requiredPermission = annotation.value();

        // 获取当前请求
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new UnauthorizedException("无法获取请求信息");
        }

        HttpServletRequest request = attributes.getRequest();

        // 获取用户权限列表（优先从attribute获取，兼容本地服务调用）
        List<String> permissions = (List<String>) request.getAttribute("permissions");

        // 如果attribute中没有，尝试从请求头获取（通过Gateway转发的情况）
        if (permissions == null || permissions.isEmpty()) {
            String permissionsHeader = request.getHeader("X-User-Permissions");
            if (StringUtils.hasText(permissionsHeader)) {
                permissions = Arrays.asList(permissionsHeader.split(","));
            }
        }

        // 获取用户ID用于日志
        String userIdHeader = request.getHeader("X-User-Id");
        Long userId = null;
        if (StringUtils.hasText(userIdHeader)) {
            try {
                userId = Long.parseLong(userIdHeader);
            } catch (NumberFormatException ignored) {
            }
        }
        if (userId == null) {
            Object attrUserId = request.getAttribute("userId");
            if (attrUserId instanceof Long) {
                userId = (Long) attrUserId;
            }
        }

        if (permissions == null || permissions.isEmpty()) {
            log.warn("用户[{}]权限列表为空，拒绝访问：{}", userId, requiredPermission);
            throw new ForbiddenException("权限不足");
        }

        // 验证权限
        if (!permissions.contains(requiredPermission)) {
            log.warn("用户[{}]权限不足，需要：{}，拥有：{}", userId, requiredPermission, permissions);
            throw new ForbiddenException("权限不足");
        }

        log.debug("用户[{}]权限验证通过：{}", userId, requiredPermission);
    }
}
