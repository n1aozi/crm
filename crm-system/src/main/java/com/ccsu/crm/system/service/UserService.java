package com.ccsu.crm.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ccsu.crm.system.entity.SysUser;
import org.springframework.web.multipart.MultipartFile;

public interface UserService extends IService<SysUser> {

    /**
     * 根据用户名或手机号分页查询用户
     */
    IPage<SysUser> selectSysByPage(long current, long size, SysUser sysUser);

    /**
     * 新增用户，可选上传头像
     */
    boolean saveWithAvatar(SysUser user, MultipartFile file);

    /**
     * 更新用户，可选上传头像
     */
    boolean updateWithAvatar(Long id, SysUser user, MultipartFile file);

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户信息
     */
    SysUser findByUsername(String username);
}
