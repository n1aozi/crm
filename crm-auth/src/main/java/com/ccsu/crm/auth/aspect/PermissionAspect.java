package com.ccsu.crm.auth.aspect;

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
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.util.List;

/**
 * @author hellowolrd  2026/06/16 10:30
 * @description: 权限切面，拦截带@RequiresPermission注解的方法并验证权限
 */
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

        // 获取用户权限列表
        List<String> permissions = (List<String>) request.getAttribute("permissions");
        if (permissions == null || permissions.isEmpty()) {
            log.warn("用户权限列表为空，拒绝访问：{}", requiredPermission);
            throw new ForbiddenException("权限不足");
        }

        // 验证权限
        if (!permissions.contains(requiredPermission)) {
            log.warn("用户权限不足，需要：{}，拥有：{}", requiredPermission, permissions);
            throw new ForbiddenException("权限不足");
        }

        log.debug("权限验证通过：{}", requiredPermission);
    }
}
