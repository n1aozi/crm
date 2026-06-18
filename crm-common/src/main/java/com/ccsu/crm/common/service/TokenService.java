package com.ccsu.crm.common.service;

/**
 * @author hellowolrd  2026/06/18 17:45
 * @description: Token管理服务接口（公共模块）
 */
public interface TokenService {

    /**
     * 检查accessToken是否在黑名单中
     *
     * @param accessToken 访问令牌
     * @return 是否在黑名单中
     */
    boolean isBlacklisted(String accessToken);
}
