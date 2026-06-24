package com.ccsu.crm.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * @author hellowolrd  2026/06/24 16:33
 * @description: 角色权限配置DTO
 */
@Data
@Schema(description = "角色权限配置DTO")
public class RolePermissionDTO {

    @NotNull(message = "角色ID不能为空")
    @Schema(description = "角色ID", example = "1", required = true)
    private Long roleId;

    @Schema(description = "菜单ID列表", example = "[1, 2, 3, 4]")
    private List<Long> menuIds;
}