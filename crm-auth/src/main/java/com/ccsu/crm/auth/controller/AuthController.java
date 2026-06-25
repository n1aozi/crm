package com.ccsu.crm.auth.controller;

import com.ccsu.crm.auth.dto.LoginRequest;
import com.ccsu.crm.auth.dto.LoginResponse;
import com.ccsu.crm.auth.dto.RegisterRequest;
import com.ccsu.crm.auth.mapper.SysMenuMapper;
import com.ccsu.crm.auth.service.AuthService;
import com.ccsu.crm.auth.util.CookieUtil;
import com.ccsu.crm.auth.util.JwtUtil;
import com.ccsu.crm.auth.util.MenuTreeUtil;
import com.ccsu.crm.auth.vo.MenuVO;
import com.ccsu.crm.common.aspect.PermissionAspect;
import com.ccsu.crm.common.dto.SysUserDTO;
import com.ccsu.crm.common.mq.MessageDto;
import com.ccsu.crm.common.mq.MqConstants;
import com.ccsu.crm.common.mq.dto.AuditLogDto;
import com.ccsu.crm.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * @author hellowolrd  2026/06/10 10:30
 * @description: 认证授权控制器
 */
@Tag(name = "认证授权", description = "用户登录、注册、Token刷新等接口")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;
    private final JwtUtil jwtUtil;
    private final SysMenuMapper sysMenuMapper;
    private final RabbitTemplate rabbitTemplate;

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request,
                                        HttpServletResponse response) {
        long startTime = System.currentTimeMillis();
        try {
            LoginResponse loginResponse = authService.login(request);
            log.info("用户登录成功，username={}", request.getUsername());

            // 设置accessToken Cookie
            Cookie accessTokenCookie = CookieUtil.createHttpOnlyCookie(
                "access_token",
                loginResponse.getAccessToken(),
                jwtUtil.getAccessTokenExpireSeconds()
            );
            response.addCookie(accessTokenCookie);

            // 设置refreshToken Cookie
            Cookie refreshTokenCookie = CookieUtil.createHttpOnlyCookie(
                "refresh_token",
                loginResponse.getRefreshToken(),
                jwtUtil.getRefreshTokenExpireSeconds()
            );
            response.addCookie(refreshTokenCookie);

            sendAuditLog(loginResponse.getUserId(), loginResponse.getUsername(), "login", startTime, "success", null);
            return Result.success("登录成功", loginResponse);
        } catch (Exception e) {
            sendAuditLog(null, request.getUsername(), "login", startTime, "failure", e.getMessage());
            throw e;
        }
    }

    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterRequest request) {
        long startTime = System.currentTimeMillis();
        try {
            authService.register(request);
            sendAuditLog(null, request.getUsername(), "register", startTime, "success", null);
            return Result.success("注册成功", null);
        } catch (Exception e) {
            sendAuditLog(null, request.getUsername(), "register", startTime, "failure", e.getMessage());
            throw e;
        }
    }

    @Operation(summary = "刷新Token")
    @PostMapping("/refresh")
    public Result<LoginResponse> refreshToken(@CookieValue(value = "refresh_token", required = false) String refreshToken,
                                               HttpServletResponse response) {
        if (refreshToken == null) {
            return Result.error("未提供刷新令牌");
        }

        LoginResponse loginResponse = authService.refreshToken(refreshToken);

        // 更新双Cookie
        Cookie accessTokenCookie = CookieUtil.createHttpOnlyCookie(
            "access_token",
            loginResponse.getAccessToken(),
            jwtUtil.getAccessTokenExpireSeconds()
        );
        Cookie refreshTokenCookie = CookieUtil.createHttpOnlyCookie(
            "refresh_token",
            loginResponse.getRefreshToken(),
            jwtUtil.getRefreshTokenExpireSeconds()
        );
        response.addCookie(accessTokenCookie);
        response.addCookie(refreshTokenCookie);

        return Result.success("刷新成功", loginResponse);
    }

    @Operation(summary = "用户登出")
    @PostMapping("/logout")
    public Result<Void> logout(@CookieValue(value = "access_token", required = false) String accessToken,
                                @RequestHeader("X-User-Id") Long userId,
                                HttpServletResponse response) {
        long startTime = System.currentTimeMillis();
        try {
            // 从accessToken解析用户名
            String username = null;
            if (accessToken != null) {
                try {
                    username = jwtUtil.getUsernameFromToken(accessToken);
                } catch (Exception ignored) {
                }
                authService.logout(userId, accessToken);
            }

            // 清除双Cookie
            Cookie accessTokenCookie = CookieUtil.createClearCookie("access_token");
            Cookie refreshTokenCookie = CookieUtil.createClearCookie("refresh_token");
            response.addCookie(accessTokenCookie);
            response.addCookie(refreshTokenCookie);

            sendAuditLog(userId, username, "logout", startTime, "success", null);
            return Result.success("登出成功", null);
        } catch (Exception e) {
            sendAuditLog(userId, null, "logout", startTime, "failure", e.getMessage());
            throw e;
        }
    }

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/me")
    public Result<SysUserDTO> getCurrentUser(@RequestHeader("X-User-Id") Long userId) {
        SysUserDTO user = authService.findByUserId(userId);
        if (user != null) {
            user.setPassword(null);
        }
        return Result.success(user);
    }

    @Operation(summary = "获取当前用户菜单")
    @GetMapping("/menus")
    public Result<List<MenuVO>> getUserMenus(@RequestHeader("X-User-Id") Long userId) {
        var menus = sysMenuMapper.selectMenusByUserId(userId);
        List<MenuVO> tree = MenuTreeUtil.buildMenuTree(menus);
        return Result.success(tree);
    }

    /**
     * 发送审计日志到MQ（发送失败不影响业务逻辑）
     *
     * @param userId    用户ID
     * @param username  用户名
     * @param action    操作动作
     * @param startTime 开始时间戳
     * @param result    操作结果（success/failure）
     * @param errorMsg  错误信息
     */
    private void sendAuditLog(Long userId, String username, String action, long startTime, String result, String errorMsg) {
        try {
            long costTime = System.currentTimeMillis() - startTime;
            String ip = getCurrentIp();

            AuditLogDto auditLogDto = AuditLogDto.builder()
                    .userId(userId)
                    .username(username)
                    .action(action)
                    .module("auth")
                    .method("AuthController." + action)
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
                    .source("crm-auth")
                    .data(auditLogDto)
                    .build();

            rabbitTemplate.convertAndSend(MqConstants.BUSINESS_EXCHANGE, "audit.log", messageDto);
        } catch (Exception e) {
            log.error("发送审计日志失败，action={}", action, e);
        }
    }

    /**
     * 获取当前请求的客户端IP
     *
     * @return 客户端IP
     */
    private String getCurrentIp() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) {
                return null;
            }
            return PermissionAspect.getClientIp(attributes.getRequest());
        } catch (Exception e) {
            return null;
        }
    }
}
