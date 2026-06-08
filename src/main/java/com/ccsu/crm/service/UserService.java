package com.ccsu.crm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ccsu.crm.entity.SysUser;

import java.util.List;

public interface UserService extends IService<SysUser> {

    SysUser getById(Long id);

    List<SysUser> listAll();

    boolean save(SysUser user);

    boolean updateById(SysUser user);

    boolean removeById(Long id);
}