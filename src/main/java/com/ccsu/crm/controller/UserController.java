package com.ccsu.crm.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ccsu.crm.common.Result;
import com.ccsu.crm.entity.SysUser;
import com.ccsu.crm.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author hellowolrd  2026/06/09 15:30
 * @description: 用户管理控制器
 */
@RestController
@RequestMapping("/sysUsers")
@Tag(name = "用户管理", description = "系统用户的增删改查接口")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/get/{id}")
    @Operation(summary = "根据ID查询用户", description = "根据用户ID获取用户详细信息")
    public Result<SysUser> getById(@Parameter(description = "用户ID") @PathVariable Long id) {
        SysUser user = userService.getById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        return Result.success(user);
    }

    @GetMapping
    @Operation(summary = "查询所有用户", description = "获取系统中所有用户列表")
    public Result<List<SysUser>> listAll() {
        return Result.success(userService.list());
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询用户", description = "根据用户名或手机号分页查询用户")
    public Result<IPage<SysUser>> selectSysByPage(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") long size,
            @Parameter(description = "查询条件") SysUser sysUser) {
        return Result.success(userService.selectSysByPage(current, size, sysUser));
    }

    @PostMapping("/insert")
    @Operation(summary = "新增用户", description = "创建一个新的系统用户")
    public Result<Boolean> insert(@Parameter(description = "用户信息") @RequestBody SysUser user) {
        return Result.success(userService.save(user));
    }

    @PutMapping("/update/{id}")
    @Operation(summary = "更新用户", description = "根据用户ID更新用户信息")
    public Result<Boolean> updateById(@Parameter(description = "用户ID") @PathVariable Long id,
                             @Parameter(description = "用户信息") @RequestBody SysUser user) {
        user.setId(id);
        return Result.success(userService.updateById(user));
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除用户", description = "根据用户ID删除用户")
    public Result<Boolean> removeById(@Parameter(description = "用户ID") @PathVariable Long id) {
        return Result.success(userService.removeById(id));
    }
}
