package com.ccsu.crm.auth.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.ccsu.crm.common.enums.MenuType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author hellowolrd  2026/06/16 15:42
 * @description: 系统菜单实体
 */
@Data
@TableName("sys_menu")
@Schema(name = "SysMenu", description = "系统菜单实体")
public class SysMenu {

    @TableId(type = IdType.AUTO)
    @Schema(description = "菜单ID", example = "1")
    private Long id;

    @TableField("parent_id")
    @Schema(description = "父菜单ID", example = "0")
    private Long parentId;

    @TableField("menu_name")
    @Schema(description = "菜单名称", example = "客户管理")
    private String menuName;

    @TableField("menu_code")
    @Schema(description = "菜单编码", example = "customer:view")
    private String menuCode;

    @Schema(description = "路由路径", example = "/customer")
    private String path;

    @Schema(description = "组件路径", example = "customer/index")
    private String component;

    @Schema(description = "菜单图标", example = "user")
    private String icon;

    @TableField("menu_type")
    @Schema(description = "菜单类型", example = "BUTTON")
    private MenuType menuType;

    @TableField("sort_order")
    @Schema(description = "排序", example = "1")
    private Integer sortOrder;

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
