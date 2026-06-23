/**
 * @author hellowolrd  2026-06-23 10:35
 * @description: 菜单树形结构工具类
 */
package com.ccsu.crm.auth.util;

import com.ccsu.crm.auth.entity.SysMenu;
import com.ccsu.crm.auth.vo.MenuVO;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class MenuTreeUtil {

    private MenuTreeUtil() {
    }

    /**
     * 将平级菜单列表构建为树形结构
     *
     * @param menus 菜单列表
     * @return 树形菜单列表
     */
    public static List<MenuVO> buildMenuTree(List<SysMenu> menus) {
        if (menus == null || menus.isEmpty()) {
            return new ArrayList<>();
        }

        // 转换为 VO
        List<MenuVO> voList = menus.stream()
                .map(MenuTreeUtil::convertToVO)
                .sorted(Comparator.comparing(MenuVO::getSortOrder))
                .collect(Collectors.toList());

        // 按 parentId 分组
        Map<Long, List<MenuVO>> parentMap = voList.stream()
                .collect(Collectors.groupingBy(menu -> menu.getParentId() != null ? menu.getParentId() : 0L));

        // 构建树：从顶级节点(parentId=0)开始
        List<MenuVO> tree = parentMap.getOrDefault(0L, new ArrayList<>());
        for (MenuVO root : tree) {
            buildChildren(root, parentMap);
        }

        return tree;
    }

    /**
     * 递归构建子节点
     */
    private static void buildChildren(MenuVO parent, Map<Long, List<MenuVO>> parentMap) {
        List<MenuVO> children = parentMap.getOrDefault(parent.getId(), new ArrayList<>());
        children.sort(Comparator.comparing(MenuVO::getSortOrder));
        parent.setChildren(children);
        for (MenuVO child : children) {
            buildChildren(child, parentMap);
        }
    }

    /**
     * 将 SysMenu 转换为 MenuVO，并规范化 path
     */
    private static MenuVO convertToVO(SysMenu menu) {
        MenuVO vo = new MenuVO();
        vo.setId(menu.getId());
        vo.setParentId(menu.getParentId());
        vo.setMenuName(menu.getMenuName());
        vo.setMenuCode(menu.getMenuCode());
        vo.setPath(normalizePath(menu.getPath()));
        vo.setComponent(menu.getComponent());
        vo.setIcon(menu.getIcon());
        vo.setMenuType(menu.getMenuType() != null ? menu.getMenuType().getCode() : null);
        vo.setSortOrder(menu.getSortOrder());
        return vo;
    }

    /**
     * 规范化路径：确保以 / 开头
     */
    private static String normalizePath(String path) {
        if (path == null || path.isEmpty()) {
            return "";
        }
        return path.startsWith("/") ? path : "/" + path;
    }
}
