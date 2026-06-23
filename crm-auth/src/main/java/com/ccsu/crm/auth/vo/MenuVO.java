/**
 * @author hellowolrd  2026-06-23 10:35
 * @description: 菜单视图对象，返回给前端的树形菜单结构
 */
package com.ccsu.crm.auth.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "菜单视图对象")
public class MenuVO {

    @Schema(description = "菜单ID")
    private Long id;

    @Schema(description = "父菜单ID")
    private Long parentId;

    @Schema(description = "菜单名称")
    private String menuName;

    @Schema(description = "菜单编码")
    private String menuCode;

    @Schema(description = "路由路径")
    private String path;

    @Schema(description = "组件路径")
    private String component;

    @Schema(description = "菜单图标")
    private String icon;

    @Schema(description = "菜单类型 1目录 2菜单")
    private Integer menuType;

    @Schema(description = "排序")
    private Integer sortOrder;

    @Schema(description = "子菜单列表")
    private List<MenuVO> children;
}
