/**
 * @author hellowolrd  2026/06/25 16:05
 * @description: 权限缓存服务，实现Redis读写与缓存失效
 */
package com.ccsu.crm.auth.service;

import com.ccsu.crm.auth.mapper.SysUserRoleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class PermissionCacheService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final SysUserRoleMapper userRoleMapper;

    /**
     * 用户权限缓存key前缀，后接userId
     */
    private static final String PERMISSION_USER_KEY = "permission:user:";

    /**
     * 角色权限缓存key前缀，后接roleId
     */
    private static final String PERMISSION_ROLE_KEY = "permission:role:";

    /**
     * 缓存过期时间：2小时
     */
    private static final long TTL_HOURS = 2L;

    /**
     * 从Redis读取用户权限集合
     *
     * @param userId 用户ID
     * @return 权限集合，未命中返回null
     */
    @SuppressWarnings("unchecked")
    public Set<String> getUserPermissions(Long userId) {
        String key = PERMISSION_USER_KEY + userId;
        Object value = redisTemplate.opsForValue().get(key);
        if (value instanceof Set) {
            return (Set<String>) value;
        }
        return null;
    }

    /**
     * 写入用户权限到Redis，TTL 2小时
     *
     * @param userId      用户ID
     * @param permissions 权限集合
     */
    public void setUserPermissions(Long userId, Set<String> permissions) {
        String key = PERMISSION_USER_KEY + userId;
        redisTemplate.opsForValue().set(key, permissions, TTL_HOURS, TimeUnit.HOURS);
        log.info("写入用户权限缓存，userId={}, 权限数量={}", userId, permissions.size());
    }

    /**
     * 清除指定用户的权限缓存
     *
     * @param userId 用户ID
     */
    public void evictUserPermissions(Long userId) {
        String key = PERMISSION_USER_KEY + userId;
        Boolean deleted = redisTemplate.delete(key);
        log.info("清除用户权限缓存，userId={}, 结果={}", userId, deleted);
    }

    /**
     * 清除指定角色的权限缓存（角色级别缓存）
     *
     * @param roleId 角色ID
     */
    public void evictRolePermissions(Long roleId) {
        String key = PERMISSION_ROLE_KEY + roleId;
        Boolean deleted = redisTemplate.delete(key);
        log.info("清除角色权限缓存，roleId={}, 结果={}", roleId, deleted);
    }

    /**
     * 清除所有拥有该角色的用户权限缓存
     * 通过查询sys_user_role表获取用户ID列表，逐个清除
     *
     * @param roleId 角色ID
     */
    public void evictByRoleId(Long roleId) {
        List<Long> userIds = userRoleMapper.selectUserIdsByRoleId(roleId);
        if (userIds == null || userIds.isEmpty()) {
            log.info("角色{}下无关联用户，无需清除用户权限缓存", roleId);
            return;
        }
        Set<String> keys = new HashSet<>();
        for (Long userId : userIds) {
            keys.add(PERMISSION_USER_KEY + userId);
        }
        Long count = redisTemplate.delete(keys);
        log.info("清除角色{}关联的用户权限缓存，用户数={}, 实际清除={}", roleId, userIds.size(), count);
    }
}
