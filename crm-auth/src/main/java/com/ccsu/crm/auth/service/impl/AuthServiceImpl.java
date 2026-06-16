package com.ccsu.crm.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ccsu.crm.auth.dto.LoginRequest;
import com.ccsu.crm.auth.dto.LoginResponse;
import com.ccsu.crm.auth.dto.RegisterRequest;
import com.ccsu.crm.auth.entity.SysUser;
import com.ccsu.crm.auth.mapper.SysUserMapper;
import com.ccsu.crm.auth.service.AuthService;
import com.ccsu.crm.auth.util.JwtUtil;
import com.ccsu.crm.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author hellowolrd  2026/06/10 10:30
 * @description: 认证授权服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public LoginResponse login(LoginRequest request) {
        // 查询用户
        SysUser user = findByUsername(request.getUsername());
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        // 验证密码
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        // 检查用户状态
        if (user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用");
        }

        // 生成Token（暂时使用默认角色，后续从数据库获取）
        List<String> roles = List.of("user");
        List<String> permissions = List.of("customer:view", "customer:edit");
        String accessToken = jwtUtil.generateAccessToken(user.getId(), user.getUsername(), roles, permissions);
        String refreshToken = jwtUtil.generateRefreshToken(user.getId());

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
        SysUser existingUser = findByUsername(request.getUsername());
        if (existingUser != null) {
            throw new BusinessException("用户名已存在");
        }

        // 创建用户
        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRealName(request.getRealName());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setStatus(1);
        user.setDeleted(0);

        sysUserMapper.insert(user);
        log.info("用户 {} 注册成功", user.getUsername());
    }

    @Override
    public LoginResponse refreshToken(String refreshToken) {
        // 验证refreshToken
        if (!jwtUtil.validateToken(refreshToken)) {
            throw new BusinessException("刷新令牌无效或已过期");
        }

        Long userId = jwtUtil.getUserIdFromToken(refreshToken);
        SysUser user = findByUserId(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 生成新的Token（暂时使用默认角色，后续从数据库获取）
        List<String> roles = List.of("user");
        List<String> permissions = List.of("customer:view", "customer:edit");
        String newAccessToken = jwtUtil.generateAccessToken(user.getId(), user.getUsername(), roles, permissions);
        String newRefreshToken = jwtUtil.generateRefreshToken(user.getId());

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
    public SysUser findByUsername(String username) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, username);
        return sysUserMapper.selectOne(wrapper);
    }

    @Override
    public SysUser findByUserId(Long userId) {
        return sysUserMapper.selectById(userId);
    }

    @Override
    public void logout(Long userId) {
        log.info("用户 {} 已登出", userId);
        // 可以在这里实现Token黑名单等逻辑
    }
}
