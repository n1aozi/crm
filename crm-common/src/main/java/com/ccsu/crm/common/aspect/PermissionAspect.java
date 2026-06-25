/**
 * @author hellowolrd  2026-06-23 10:30
 * @description: 权限切面，拦截带@RequiresPermission注解的方法并验证权限，同时记录审计日志
 */
package com.ccsu.crm.common.aspect;

import com.ccsu.crm.common.annotation.RequiresPermission;
import com.ccsu.crm.common.exception.ForbiddenException;
import com.ccsu.crm.common.exception.UnauthorizedException;
import com.ccsu.crm.common.mq.MessageDto;
import com.ccsu.crm.common.mq.MqConstants;
import com.ccsu.crm.common.mq.dto.AuditLogDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Slf4j
@Aspect
@Component
@ConditionalOnClass(RabbitTemplate.class)
public class PermissionAspect {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Around("@annotation(com.ccsu.crm.common.annotation.RequiresPermission)")
    public Object checkPermission(ProceedingJoinPoint joinPoint) throws Throwable {
        // 获取方法上的注解
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        RequiresPermission annotation = method.getAnnotation(RequiresPermission.class);

        if (annotation == null) {
            return joinPoint.proceed();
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

        // 权限校验通过，执行目标方法并记录审计日志
        String username = request.getHeader("X-User-Name");
        String ip = getClientIp(request);
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String fullMethod = className + "." + method.getName();
        String params = serializeArgs(joinPoint.getArgs());

        long startTime = System.currentTimeMillis();
        String auditResult = "success";
        String errorMsg = null;
        try {
            return joinPoint.proceed();
        } catch (Throwable e) {
            auditResult = "failure";
            errorMsg = e.getMessage();
            throw e;
        } finally {
            long costTime = System.currentTimeMillis() - startTime;
            sendAuditLog(userId, username, requiredPermission, className, fullMethod, params, ip, auditResult, costTime, errorMsg);
        }
    }

    /**
     * 发送审计日志到MQ（发送失败不影响业务逻辑）
     */
    private void sendAuditLog(Long userId, String username, String action, String module, String method,
                             String params, String ip, String result, Long costTime, String errorMsg) {
        try {
            AuditLogDto auditLogDto = AuditLogDto.builder()
                    .userId(userId)
                    .username(username)
                    .action(action)
                    .module(module)
                    .method(method)
                    .params(params)
                    .ip(ip)
                    .result(result)
                    .costTime(costTime)
                    .errorMsg(errorMsg)
                    .createTime(LocalDateTime.now())
                    .build();

            MessageDto<AuditLogDto> messageDto = MessageDto.<AuditLogDto>builder()
                    .messageId(UUID.randomUUID().toString())
                    .eventType("audit")
                    .timestamp(System.currentTimeMillis())
                    .source("crm-common")
                    .data(auditLogDto)
                    .build();

            rabbitTemplate.convertAndSend(MqConstants.BUSINESS_EXCHANGE, "audit.log", messageDto);
        } catch (Exception e) {
            log.error("发送审计日志失败", e);
        }
    }

    /**
     * 序列化方法参数为JSON
     */
    private String serializeArgs(Object[] args) {
        try {
            return objectMapper.writeValueAsString(args);
        } catch (Exception e) {
            return Arrays.toString(args);
        }
    }

    /**
     * 从HttpServletRequest获取客户端IP
     * 优先级：X-Forwarded-For > X-Real-IP > RemoteAddr
     *
     * @param request HTTP请求
     * @return 客户端IP
     */
    public static String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(ip) && !"unknown".equalsIgnoreCase(ip)) {
            // X-Forwarded-For可能包含多个IP，取第一个
            int commaIndex = ip.indexOf(',');
            if (commaIndex > 0) {
                ip = ip.substring(0, commaIndex).trim();
            }
            return ip;
        }
        ip = request.getHeader("X-Real-IP");
        if (StringUtils.hasText(ip) && !"unknown".equalsIgnoreCase(ip)) {
            return ip;
        }
        return request.getRemoteAddr();
    }
}
