package com.ccsu.crm.auth.service;

/**
 * @author hellowolrd  2026/06/18 17:15
 * @description: Token管理服务接口
 */
public interface TokenService extends com.ccsu.crm.common.service.TokenService {

    /**
     * 存储refreshToken到Redis
     *
     * @param userId 用户ID
     * @param refreshToken 刷新令牌
     */
    void storeRefreshToken(Long userId, String refreshToken);

    /**
     * 验证refreshToken是否有效
     *
     * @param userId 用户ID
     * @param refreshToken 刷新令牌
     * @return 是否有效
     */
    boolean validateRefreshToken(Long userId, String refreshToken);

    /**
     * 删除refreshToken（用于登出或撤销）
     *
     * @param userId 用户ID
     */
    void deleteRefreshToken(Long userId);

    /**
     * 将accessToken加入黑名单
     *
     * @param accessToken 访问令牌
     * @param expireSeconds 过期时间（秒）
     */
    void addToBlacklist(String accessToken, long expireSeconds);
}
