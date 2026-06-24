package com.ccsu.crm.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * @author hellowolrd  2026/06/24 16:32
 * @description: 角色DTO
 */
@Data
@Schema(description = "角色DTO")
public class RoleDTO {

    @Schema(description = "角色ID（编辑时必填）", example = "1")
    private Long id;

    @NotBlank(message = "角色编码不能为空")
    @Schema(description = "角色编码", example = "SALES_MANAGER", required = true)
    private String roleCode;

    @NotBlank(message = "角色名称不能为空")
    @Schema(description = "角色名称", example = "销售经理", required = true)
    private String roleName;

    @Schema(description = "角色描述", example = "销售部门经理")
    private String description;

    @Schema(description = "状态（0禁用，1启用）", example = "1")
    private Integer status;
}