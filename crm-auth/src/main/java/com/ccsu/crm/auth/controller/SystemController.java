package com.ccsu.crm.auth.controller;

import com.ccsu.crm.auth.entity.SysUser;
import com.ccsu.crm.auth.service.AuthService;
import com.ccsu.crm.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * @author hellowolrd  2026/06/10 10:30
 * @description: 系统管理控制器（供内部服务调用）
 */
@Tag(name = "系统管理", description = "系统管理接口，供内部服务调用")
@RestController
@RequestMapping("/api/v1/system")
@RequiredArgsConstructor
public class SystemController {

    private final AuthService authService;

    @Operation(summary = "根据用户ID查询用户信息")
    @GetMapping("/user/{userId}")
    public Result<SysUser> getUserById(@PathVariable Long userId) {
        SysUser user = authService.findByUserId(userId);
        if (user != null) {
            user.setPassword(null);
        }
        return Result.success(user);
    }

    @Operation(summary = "验证Token有效性")
    @GetMapping("/token/validate")
    public Result<Map<String, Object>> validateToken(@RequestParam Long userId) {
        SysUser user = authService.findByUserId(userId);
        Map<String, Object> result = new HashMap<>();
        result.put("valid", user != null && user.getStatus() == 1);
        result.put("userId", userId);
        if (user != null) {
            result.put("username", user.getUsername());
            result.put("role", user.getRole());
        }
        return Result.success(result);
    }
}
