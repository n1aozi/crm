package com.ccsu.crm.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ccsu.crm.entity.SysUser;
import com.ccsu.crm.mapper.SysUserMapper;
import com.ccsu.crm.service.UserService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements UserService {

    @Override
    public SysUser getById(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public List<SysUser> listAll() {
        return baseMapper.selectList(null);
    }

    @Override
    public boolean save(SysUser user) {
        return baseMapper.insert(user) > 0;
    }

    @Override
    public boolean updateById(SysUser user) {
        return baseMapper.updateById(user) > 0;
    }

    @Override
    public boolean removeById(Long id) {
        return baseMapper.deleteById(id) > 0;
    }
}