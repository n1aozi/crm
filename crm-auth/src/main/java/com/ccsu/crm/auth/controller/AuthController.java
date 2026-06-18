package com.ccsu.crm.auth.controller;

import com.ccsu.crm.auth.dto.LoginRequest;
import com.ccsu.crm.auth.dto.LoginResponse;
import com.ccsu.crm.auth.dto.RegisterRequest;
import com.ccsu.crm.auth.service.AuthService;
import com.ccsu.crm.common.dto.SysUserDTO;
import com.ccsu.crm.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import lombok.extern.slf4j.Slf4j;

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

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        log.info("进入登录接口，请求参数: {}", request);
        return Result.success("登录成功", response);
    }

    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return Result.success("注册成功", null);
    }

    @Operation(summary = "刷新Token")
    @PostMapping("/refresh")
    public Result<LoginResponse> refreshToken(@RequestParam String refreshToken) {
        LoginResponse response = authService.refreshToken(refreshToken);
        return Result.success("刷新成功", response);
    }

    @Operation(summary = "用户登出")
    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader("X-User-Id") Long userId) {
        authService.logout(userId);
        return Result.success("登出成功", null);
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
}
