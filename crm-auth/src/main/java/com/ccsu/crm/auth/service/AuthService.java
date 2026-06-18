package com.ccsu.crm.auth.service;

import com.ccsu.crm.auth.dto.LoginRequest;
import com.ccsu.crm.auth.dto.LoginResponse;
import com.ccsu.crm.auth.dto.RegisterRequest;
import com.ccsu.crm.common.dto.SysUserDTO;

/**
 * @author hellowolrd  2026/06/10 10:30
 * @description: 认证授权服务接口
 */
public interface AuthService {

    /**
     * 用户登录
     *
     * @param request 登录请求
     * @return 登录响应
     */
    LoginResponse login(LoginRequest request);

    /**
     * 用户注册
     *
     * @param request 注册请求
     */
    void register(RegisterRequest request);

    /**
     * 刷新Token
     *
     * @param refreshToken 刷新令牌
     * @return 登录响应
     */
    LoginResponse refreshToken(String refreshToken);

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户信息
     */
    SysUserDTO findByUsername(String username);

    /**
     * 根据用户ID查询用户
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    SysUserDTO findByUserId(Long userId);

    /**
     * 用户登出
     *
     * @param userId 用户ID
     * @param accessToken 访问令牌
     */
    void logout(Long userId, String accessToken);
}
