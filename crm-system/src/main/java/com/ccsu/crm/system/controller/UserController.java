package com.ccsu.crm.system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ccsu.crm.common.dto.SysUserDTO;
import com.ccsu.crm.common.result.Result;
import com.ccsu.crm.system.entity.SysUser;
import com.ccsu.crm.system.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/sysUsers")
@Tag(name = "用户管理", description = "系统用户的增删改查接口")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 将 SysUser 转换为 SysUserDTO
     */
    private SysUserDTO convertToDTO(SysUser user) {
        if (user == null) {
            return null;
        }
        SysUserDTO dto = new SysUserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setPassword(user.getPassword());
        dto.setRealName(user.getRealName());
        dto.setPhone(user.getPhone());
        dto.setEmail(user.getEmail());
        dto.setAvatar(user.getAvatar());
        dto.setStatus(user.getStatus());
        dto.setCreateTime(user.getCreateTime());
        dto.setUpdateTime(user.getUpdateTime());
        return dto;
    }

    @GetMapping("/get/{id}")
    @Operation(summary = "根据ID查询用户", description = "根据用户ID获取用户详细信息")
    public Result<SysUserDTO> getById(@Parameter(description = "用户ID") @PathVariable Long id) {
        SysUser user = userService.getById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        return Result.success(convertToDTO(user));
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

    @PostMapping(value = "/insert", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "新增用户", description = "创建新用户，可选上传头像")
    public Result<Boolean> insert(
            @Parameter(description = "用户信息") @RequestPart("user") SysUser user,
            @Parameter(description = "头像文件") @RequestParam(value = "file", required = false) MultipartFile file) {
        return Result.success(userService.saveWithAvatar(user, file));
    }

    @PutMapping(value = "/update/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "更新用户", description = "根据用户ID更新用户信息，可选上传头像")
    public Result<Boolean> updateById(
            @Parameter(description = "用户ID") @PathVariable Long id,
            @Parameter(description = "用户信息") @RequestPart("user") SysUser user,
            @Parameter(description = "头像文件") @RequestParam(value = "file", required = false) MultipartFile file) {
        return Result.success(userService.updateWithAvatar(id, user, file));
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除用户", description = "根据用户ID删除用户")
    public Result<Boolean> removeById(@Parameter(description = "用户ID") @PathVariable Long id) {
        return Result.success(userService.removeById(id));
    }

    @GetMapping("/getByUsername")
    @Operation(summary = "根据用户名查询用户", description = "供内部服务调用，根据用户名获取用户信息")
    public Result<SysUserDTO> getByUsername(@Parameter(description = "用户名") @RequestParam String username) {
        SysUser user = userService.findByUsername(username);
        if (user == null) {
            return Result.success(null);
        }
        return Result.success(convertToDTO(user));
    }

    @PostMapping("/create")
    @Operation(summary = "创建用户", description = "供内部服务调用，创建新用户")
    public Result<Boolean> create(@RequestBody SysUser user) {
        return Result.success(userService.save(user));
    }
}
