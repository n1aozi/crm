package com.ccsu.crm.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ccsu.crm.auth.entity.SysRole;
import com.ccsu.crm.auth.entity.SysRoleMenu;
import com.ccsu.crm.auth.entity.SysUserRole;
import com.ccsu.crm.auth.event.PermissionChangeEvent;
import com.ccsu.crm.auth.mapper.SysRoleMapper;
import com.ccsu.crm.auth.mapper.SysRoleMenuMapper;
import com.ccsu.crm.auth.mapper.SysUserRoleMapper;
import com.ccsu.crm.common.dto.RoleDTO;
import com.ccsu.crm.common.dto.RolePermissionDTO;
import com.ccsu.crm.common.dto.UserRoleDTO;
import com.ccsu.crm.common.mq.dto.PermissionChangeEventDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author hellowolrd  2026/06/24 16:35
 * @description: 角色服务类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysRoleService {

    private final SysRoleMapper roleMapper;
    private final SysRoleMenuMapper roleMenuMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final ApplicationEventPublisher applicationEventPublisher;

    /**
     * 查询所有角色
     *
     * @return 角色列表
     */
    public List<SysRole> listAllRoles() {
        return roleMapper.selectList(
                new LambdaQueryWrapper<SysRole>()
                        .eq(SysRole::getDeleted, 0)
                        .orderByDesc(SysRole::getCreateTime)
        );
    }

    /**
     * 根据ID查询角色
     *
     * @param id 角色ID
     * @return 角色信息
     */
    public SysRole getRoleById(Long id) {
        return roleMapper.selectById(id);
    }

    /**
     * 创建角色
     *
     * @param roleDTO 角色DTO
     * @return 创建的角色
     */
    @Transactional(rollbackFor = Exception.class)
    public SysRole createRole(RoleDTO roleDTO) {
        SysRole role = new SysRole();
        role.setRoleCode(roleDTO.getRoleCode());
        role.setRoleName(roleDTO.getRoleName());
        role.setDescription(roleDTO.getDescription());
        role.setStatus(roleDTO.getStatus() != null ? roleDTO.getStatus() : 1);
        roleMapper.insert(role);
        return role;
    }

    /**
     * 更新角色
     *
     * @param roleDTO 角色DTO
     * @return 更新后的角色
     */
    @Transactional(rollbackFor = Exception.class)
    public SysRole updateRole(RoleDTO roleDTO) {
        SysRole role = roleMapper.selectById(roleDTO.getId());
        if (role == null) {
            throw new RuntimeException("角色不存在");
        }
        role.setRoleCode(roleDTO.getRoleCode());
        role.setRoleName(roleDTO.getRoleName());
        role.setDescription(roleDTO.getDescription());
        if (roleDTO.getStatus() != null) {
            role.setStatus(roleDTO.getStatus());
        }
        roleMapper.updateById(role);
        return role;
    }

    /**
     * 删除角色
     *
     * @param id 角色ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(Long id) {
        // 删除角色
        roleMapper.deleteById(id);
        // 删除角色菜单关联
        roleMenuMapper.deleteByRoleId(id);
    }

    /**
     * 配置角色权限
     *
     * @param permissionDTO 权限配置DTO
     */
    @Transactional(rollbackFor = Exception.class)
    public void configurePermissions(RolePermissionDTO permissionDTO) {
        // 先删除原有的角色菜单关联
        roleMenuMapper.deleteByRoleId(permissionDTO.getRoleId());

        // 批量插入新的角色菜单关联
        if (permissionDTO.getMenuIds() != null && !permissionDTO.getMenuIds().isEmpty()) {
            for (Long menuId : permissionDTO.getMenuIds()) {
                SysRoleMenu roleMenu = new SysRoleMenu();
                roleMenu.setRoleId(permissionDTO.getRoleId());
                roleMenu.setMenuId(menuId);
                roleMenuMapper.insert(roleMenu);
            }
        }

        // 事务内发送权限变更消息（角色权限变更影响所有拥有该角色的用户）
        sendPermissionChangeEvent(PermissionChangeEventDto.builder()
                .roleId(permissionDTO.getRoleId())
                .userId(null)
                .changeType("role_permission")
                .operatorId(null)
                .build());
    }

    /**
     * 获取角色的菜单ID列表
     *
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    public List<Long> getRoleMenuIds(Long roleId) {
        return roleMenuMapper.selectMenuIdsByRoleId(roleId);
    }

    /**
     * 获取用户的角色ID列表
     *
     * @param userId 用户ID
     * @return 角色ID列表
     */
    public List<Long> getUserRoleIds(Long userId) {
        return userRoleMapper.selectRoleIdsByUserId(userId);
    }

    /**
     * 为用户分配角色
     *
     * @param userRoleDTO 用户角色分配DTO
     */
    @Transactional(rollbackFor = Exception.class)
    public void assignRolesToUser(UserRoleDTO userRoleDTO) {
        // 先删除原有的用户角色关联
        userRoleMapper.deleteByUserId(userRoleDTO.getUserId());

        // 批量插入新的用户角色关联
        if (userRoleDTO.getRoleIds() != null && !userRoleDTO.getRoleIds().isEmpty()) {
            for (Long roleId : userRoleDTO.getRoleIds()) {
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(userRoleDTO.getUserId());
                userRole.setRoleId(roleId);
                userRoleMapper.insert(userRole);
            }
        }

        // 事务内发送权限变更消息（用户角色变更影响该用户）
        sendPermissionChangeEvent(PermissionChangeEventDto.builder()
                .userId(userRoleDTO.getUserId())
                .roleId(null)
                .changeType("user_role")
                .operatorId(null)
                .build());
    }

    /**
     * 发送权限变更事件消息
     * 通过 Spring 事件机制发布，事务提交后由 PermissionChangeEventPublisher 监听并发送到 RabbitMQ
     * 事件发布失败不影响业务逻辑，try-catch包裹
     *
     * @param eventDto 权限变更事件DTO
     */
    private void sendPermissionChangeEvent(PermissionChangeEventDto eventDto) {
        try {
            applicationEventPublisher.publishEvent(new PermissionChangeEvent(this, eventDto));
            log.info("发布权限变更事件成功，changeType={}, userId={}, roleId={}",
                    eventDto.getChangeType(), eventDto.getUserId(), eventDto.getRoleId());
        } catch (Exception e) {
            log.error("发布权限变更事件失败，changeType={}, userId={}, roleId={}",
                    eventDto.getChangeType(), eventDto.getUserId(), eventDto.getRoleId(), e);
        }
    }
}