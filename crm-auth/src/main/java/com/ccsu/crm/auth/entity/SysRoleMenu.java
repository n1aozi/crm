/**
 * @author hellowolrd  2026-06-17 11:30:00
 * @description: 角色菜单关联实体
 */
package com.ccsu.crm.auth.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_role_menu")
@Schema(name = "SysRoleMenu", description = "角色菜单关联实体")
public class SysRoleMenu {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID", example = "1")
    private Long id;

    @TableField("role_id")
    @Schema(description = "角色ID", example = "1")
    private Long roleId;

    @TableField("menu_id")
    @Schema(description = "菜单ID", example = "1")
    private Long menuId;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
