package com.ccsu.crm.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ccsu.crm.auth.entity.SysMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author hellowolrd  2026/06/16 15:42
 * @description: 菜单Mapper接口
 */
@Mapper
public interface SysMenuMapper extends BaseMapper<SysMenu> {

    /**
     * 根据用户ID查询权限编码列表（指定菜单类型的 menu_code）
     *
     * @param userId   用户ID
     * @param menuType 菜单类型（通常为 BUTTON）
     * @return 权限编码列表
     */
    @Select("SELECT DISTINCT m.menu_code FROM sys_menu m " +
            "INNER JOIN sys_role_menu rm ON m.id = rm.menu_id " +
            "INNER JOIN sys_user_role ur ON rm.role_id = ur.role_id " +
            "WHERE ur.user_id = #{userId} AND m.menu_type = #{menuType} AND m.status = 1 AND m.deleted = 0")
    List<String> selectPermissionCodesByUserId(@Param("userId") Long userId, @Param("menuType") int menuType);
}
