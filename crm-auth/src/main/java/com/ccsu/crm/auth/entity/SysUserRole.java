package com.ccsu.crm.auth.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author hellowolrd  2026/06/16 15:42
 * @description: 用户角色关联实体
 */
@Data
@TableName("sys_user_role")
@Schema(name = "SysUserRole", description = "用户角色关联实体")
public class SysUserRole {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID", example = "1")
    private Long id;

    @TableField("user_id")
    @Schema(description = "用户ID", example = "1")
    private Long userId;

    @TableField("role_id")
    @Schema(description = "角色ID", example = "1")
    private Long roleId;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
