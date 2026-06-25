package com.ccsu.crm.auth.service.impl;

import com.ccsu.crm.auth.dto.LoginRequest;
import com.ccsu.crm.auth.dto.LoginResponse;
import com.ccsu.crm.auth.dto.RegisterRequest;
import com.ccsu.crm.auth.mapper.SysMenuMapper;
import com.ccsu.crm.auth.mapper.SysUserRoleMapper;
import com.ccsu.crm.auth.service.AuthService;
import com.ccsu.crm.auth.service.PermissionCacheService;
import com.ccsu.crm.auth.service.TokenService;
import com.ccsu.crm.auth.util.JwtUtil;
import com.ccsu.crm.common.dto.SysUserDTO;
import com.ccsu.crm.common.enums.MenuType;
import com.ccsu.crm.common.exception.BusinessException;
import com.ccsu.crm.common.feign.SystemUserClient;
import com.ccsu.crm.common.mq.MessageDto;
import com.ccsu.crm.common.mq.MqConstants;
import com.ccsu.crm.common.mq.dto.NotificationDto;
import com.ccsu.crm.common.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * @author hellowolrd  2026/06/10 10:30
 * @description: 认证授权服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SystemUserClient systemUserClient;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysMenuMapper sysMenuMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final RabbitTemplate rabbitTemplate;
    private final PermissionCacheService permissionCacheService;

    @Override
    public LoginResponse login(LoginRequest request) {
        // 查询用户
        SysUserDTO user = findByUsername(request.getUsername());
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        // 调试日志
        log.info("输入密码: {}", request.getPassword());
        log.info("数据库密码: {}", user.getPassword());
        log.info("密码匹配结果: {}", passwordEncoder.matches(request.getPassword(), user.getPassword()));

        // 验证密码
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        // 检查用户状态
        if (user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用");
        }

        // 从数据库获取用户角色和权限
        List<String> roles = getUserRoles(user.getId());
        List<String> permissions = getUserPermissions(user.getId());
        String accessToken = jwtUtil.generateAccessToken(user.getId(), user.getUsername(), roles, permissions);
        String refreshToken = jwtUtil.generateRefreshToken(user.getId());

        // 存储refreshToken到Redis
        tokenService.storeRefreshToken(user.getId(), refreshToken);

        log.info("用户 {} 登录成功", user.getUsername());

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .userId(user.getId())
                .username(user.getUsername())
                .realName(user.getRealName())
                .roles(roles)
                .permissions(permissions)
                .build();
    }

    @Override
    public void register(RegisterRequest request) {
        // 检查用户名是否已存在
        SysUserDTO existingUser = findByUsername(request.getUsername());
        if (existingUser != null) {
            throw new BusinessException("用户名已存在");
        }

        // 通过Feign调用system服务创建用户
        SysUserDTO user = new SysUserDTO();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRealName(request.getRealName());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setStatus(1);

        systemUserClient.createUser(user);
        log.info("用户 {} 注册成功", user.getUsername());

        // 发送注册通知（失败不影响注册逻辑）
        sendRegisterNotification(user);
    }

    /**
     * 发送注册通知到通知队列
     * 通知发送失败仅记录日志，不影响注册主流程
     *
     * @param user 新注册用户信息
     */
    private void sendRegisterNotification(SysUserDTO user) {
        try {
            // createUser 返回 Boolean，需重新查询获取用户ID
            SysUserDTO newUser = findByUsername(user.getUsername());
            Long userId = newUser != null ? newUser.getId() : null;

            NotificationDto notificationDto = NotificationDto.builder()
                    .type("inbox")
                    .userId(userId)
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .phone(user.getPhone())
                    .content("欢迎注册 CRM 系统！您的账号已创建成功。")
                    .template("welcome_register")
                    .build();

            MessageDto<NotificationDto> messageDto = MessageDto.<NotificationDto>builder()
                    .messageId(UUID.randomUUID().toString())
                    .eventType("notification")
                    .timestamp(System.currentTimeMillis())
                    .source("crm-auth")
                    .data(notificationDto)
                    .build();

            rabbitTemplate.convertAndSend(MqConstants.BUSINESS_EXCHANGE, "notification.register", messageDto);
            log.info("注册通知发送成功，username={}", user.getUsername());
        } catch (Exception e) {
            log.error("注册通知发送失败，username={}", user.getUsername(), e);
        }
    }

    @Override
    public LoginResponse refreshToken(String refreshToken) {
        // 验证refreshToken
        if (!jwtUtil.validateToken(refreshToken)) {
            throw new BusinessException("刷新令牌无效或已过期");
        }

        Long userId = jwtUtil.getUserIdFromToken(refreshToken);

        // 验证Redis中的refreshToken
        if (!tokenService.validateRefreshToken(userId, refreshToken)) {
            throw new BusinessException("刷新令牌无效或已被撤销");
        }

        SysUserDTO user = findByUserId(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 从数据库获取用户角色和权限
        List<String> roles = getUserRoles(user.getId());
        List<String> permissions = getUserPermissions(user.getId());
        String newAccessToken = jwtUtil.generateAccessToken(user.getId(), user.getUsername(), roles, permissions);
        String newRefreshToken = jwtUtil.generateRefreshToken(user.getId());

        // 更新Redis中的refreshToken
        tokenService.storeRefreshToken(user.getId(), newRefreshToken);

        return LoginResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .userId(user.getId())
                .username(user.getUsername())
                .realName(user.getRealName())
                .roles(roles)
                .permissions(permissions)
                .build();
    }

    @Override
    public SysUserDTO findByUsername(String username) {
        Result<SysUserDTO> result = systemUserClient.getUserByUsername(username);
        if (result == null || result.getData() == null) {
            return null;
        }
        return result.getData();
    }

    @Override
    public SysUserDTO findByUserId(Long userId) {
        Result<SysUserDTO> result = systemUserClient.getUserById(userId);
        if (result == null || result.getData() == null) {
            return null;
        }
        return result.getData();
    }

    @Override
    public void logout(Long userId, String accessToken) {
        // 将accessToken加入黑名单
        long expireSeconds = jwtUtil.getAccessTokenExpireSeconds();
        tokenService.addToBlacklist(accessToken, expireSeconds);

        // 删除Redis中的refreshToken
        tokenService.deleteRefreshToken(userId);

        log.info("用户 {} 已登出，token已加入黑名单", userId);
    }

    /**
     * 获取用户角色列表
     *
     * @param userId 用户ID
     * @return 角色编码列表
     */
    private List<String> getUserRoles(Long userId) {
        List<String> roles = sysUserRoleMapper.selectRoleCodesByUserId(userId);
        return roles != null ? roles : Collections.emptyList();
    }

    /**
     * 获取用户权限列表
     * 优先读Redis缓存，缓存未命中时查DB并回填缓存
     *
     * @param userId 用户ID
     * @return 权限编码列表
     */
    private List<String> getUserPermissions(Long userId) {
        // 优先读缓存
        Set<String> cached = permissionCacheService.getUserPermissions(userId);
        if (cached != null && !cached.isEmpty()) {
            log.info("命中用户权限缓存，userId={}, 权限数量={}", userId, cached.size());
            return new java.util.ArrayList<>(cached);
        }
        // 缓存未命中，查DB
        List<String> permissions = sysMenuMapper.selectPermissionCodesByUserId(userId, MenuType.BUTTON.getCode());
        if (permissions == null) {
            permissions = Collections.emptyList();
        }
        // 回填缓存
        if (!permissions.isEmpty()) {
            permissionCacheService.setUserPermissions(userId, new HashSet<>(permissions));
        }
        return permissions;
    }
}
