package com.ccsu.crm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ccsu.crm.entity.SysUser;

/**
 * @author hellowolrd  2026/06/09 15:30
 * @description: 用户服务接口
 */
public interface UserService extends IService<SysUser> {

    /**
     * 根据用户名或手机号分页查询用户
     * @param current 当前页
     * @param size 每页大小
     * @param sysUser 查询条件
     * @return 分页结果
     */
    IPage<SysUser> selectSysByPage(long current, long size, SysUser sysUser);
}
