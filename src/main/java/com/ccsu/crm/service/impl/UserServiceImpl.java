package com.ccsu.crm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ccsu.crm.entity.SysUser;
import com.ccsu.crm.mapper.SysUserMapper;
import com.ccsu.crm.service.UserService;
import org.springframework.stereotype.Service;

/**
 * @author hellowolrd  2026/06/09 15:30
 * @description: 用户服务实现类
 */
@Service
public class UserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements UserService {

    @Override
    public IPage<SysUser> selectSysByPage(long current, long size, SysUser sysUser) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(sysUser.getUsername()), SysUser::getUsername, sysUser.getUsername())
               .or()
               .like(StringUtils.isNotBlank(sysUser.getPhone()), SysUser::getPhone, sysUser.getPhone());
        return page(new Page<>(current, size), wrapper);
    }
}
