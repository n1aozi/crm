package com.ccsu.crm.auth.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author hellowolrd  2026/06/16 15:42
 * @description: 系统角色实体
 */
@Data
@TableName("sys_role")
@Schema(name = "SysRole", description = "系统角色实体")
public class SysRole {

    @TableId(type = IdType.AUTO)
    @Schema(description = "角色ID", example = "1")
    private Long id;

    @TableField("role_code")
    @Schema(description = "角色编码", example = "ADMIN")
    private String roleCode;

    @TableField("role_name")
    @Schema(description = "角色名称", example = "超级管理员")
    private String roleName;

    @Schema(description = "角色描述", example = "拥有系统所有权限")
    private String description;

    @Schema(description = "状态（0禁用，1启用）", example = "1")
    private Integer status;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @TableLogic
    @Schema(description = "删除标识（0未删除，1已删除）", example = "0")
    private Integer deleted;
}
