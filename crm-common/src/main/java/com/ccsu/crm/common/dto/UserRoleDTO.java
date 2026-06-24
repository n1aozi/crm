package com.ccsu.crm.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * @author hellowolrd  2026/06/24 20:15
 * @description: 用户角色分配DTO
 */
@Data
@Schema(description = "用户角色分配DTO")
public class UserRoleDTO {

    @NotNull(message = "用户ID不能为空")
    @Schema(description = "用户ID", example = "1", required = true)
    private Long userId;

    @Schema(description = "角色ID列表", example = "[1, 2]")
    private List<Long> roleIds;
}