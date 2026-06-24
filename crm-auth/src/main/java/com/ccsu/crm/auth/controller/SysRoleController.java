package com.ccsu.crm.auth.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ccsu.crm.auth.entity.SysMenu;
import com.ccsu.crm.auth.entity.SysRole;
import com.ccsu.crm.auth.mapper.SysMenuMapper;
import com.ccsu.crm.auth.service.SysRoleService;
import com.ccsu.crm.common.dto.RoleDTO;
import com.ccsu.crm.common.dto.RolePermissionDTO;
import com.ccsu.crm.common.dto.UserRoleDTO;
import com.ccsu.crm.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author hellowolrd  2026/06/24 16:38
 * @description: 角色管理控制器
 */
@Tag(name = "角色管理", description = "角色管理接口")
@RestController
@RequestMapping("/system/roles")
@RequiredArgsConstructor
public class SysRoleController {

    private final SysRoleService roleService;
    private final SysMenuMapper menuMapper;

    @Operation(summary = "查询所有角色")
    @GetMapping
    public Result<List<SysRole>> listRoles() {
        List<SysRole> roles = roleService.listAllRoles();
        return Result.success(roles);
    }

    @Operation(summary = "根据ID查询角色")
    @GetMapping("/{id}")
    public Result<SysRole> getRoleById(@PathVariable Long id) {
        SysRole role = roleService.getRoleById(id);
        if (role == null) {
            return Result.error("角色不存在");
        }
        return Result.success(role);
    }

    @Operation(summary = "创建角色")
    @PostMapping
    public Result<SysRole> createRole(@Validated @RequestBody RoleDTO roleDTO) {
        SysRole role = roleService.createRole(roleDTO);
        return Result.success("创建成功", role);
    }

    @Operation(summary = "更新角色")
    @PutMapping("/{id}")
    public Result<SysRole> updateRole(@PathVariable Long id, @Validated @RequestBody RoleDTO roleDTO) {
        roleDTO.setId(id);
        SysRole role = roleService.updateRole(roleDTO);
        return Result.success("更新成功", role);
    }

    @Operation(summary = "删除角色")
    @DeleteMapping("/{id}")
    public Result<Void> deleteRole(@PathVariable Long id) {
        roleService.deleteRole(id);
        return Result.success("删除成功", null);
    }

    @Operation(summary = "配置角色权限")
    @PostMapping("/permissions")
    public Result<Void> configurePermissions(@Validated @RequestBody RolePermissionDTO permissionDTO) {
        roleService.configurePermissions(permissionDTO);
        return Result.success("权限配置成功", null);
    }

    @Operation(summary = "获取角色的菜单ID列表")
    @GetMapping("/{roleId}/menus")
    public Result<List<Long>> getRoleMenus(@PathVariable Long roleId) {
        List<Long> menuIds = roleService.getRoleMenuIds(roleId);
        return Result.success(menuIds);
    }

    @Operation(summary = "获取所有菜单（用于权限配置）")
    @GetMapping("/menus/all")
    public Result<List<SysMenu>> getAllMenus() {
        List<SysMenu> menus = menuMapper.selectList(
                new LambdaQueryWrapper<SysMenu>()
                        .eq(SysMenu::getDeleted, 0)
                        .orderByAsc(SysMenu::getSortOrder)
        );
        return Result.success(menus);
    }

    @Operation(summary = "获取用户的角色ID列表")
    @GetMapping("/users/{userId}/roles")
    public Result<List<Long>> getUserRoles(@PathVariable Long userId) {
        List<Long> roleIds = roleService.getUserRoleIds(userId);
        return Result.success(roleIds);
    }

    @Operation(summary = "为用户分配角色")
    @PostMapping("/users/assign")
    public Result<Void> assignRolesToUser(@Validated @RequestBody UserRoleDTO userRoleDTO) {
        roleService.assignRolesToUser(userRoleDTO);
        return Result.success("角色分配成功", null);
    }
}