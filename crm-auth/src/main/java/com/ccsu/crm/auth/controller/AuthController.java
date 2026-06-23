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
import com.ccsu.crm.common.dto.SysUserDTO;
import com.ccsu.crm.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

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

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request,
                                        HttpServletResponse response) {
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

        return Result.success("登录成功", loginResponse);
    }

    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return Result.success("注册成功", null);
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
        if (accessToken != null) {
            authService.logout(userId, accessToken);
        }

        // 清除双Cookie
        Cookie accessTokenCookie = CookieUtil.createClearCookie("access_token");
        Cookie refreshTokenCookie = CookieUtil.createClearCookie("refresh_token");
        response.addCookie(accessTokenCookie);
        response.addCookie(refreshTokenCookie);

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

    @Operation(summary = "获取当前用户菜单")
    @GetMapping("/menus")
    public Result<List<MenuVO>> getUserMenus(@RequestHeader("X-User-Id") Long userId) {
        var menus = sysMenuMapper.selectMenusByUserId(userId);
        List<MenuVO> tree = MenuTreeUtil.buildMenuTree(menus);
        return Result.success(tree);
    }
}
