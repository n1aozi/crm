/**
 * @author hellowolrd 2026-06-14
 * @description: 系统用户服务实现类
 */
package com.ccsu.crm.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ccsu.crm.common.utils.OSSUtil;
import com.ccsu.crm.system.entity.SysUser;
import com.ccsu.crm.system.mapper.SysUserMapper;
import com.ccsu.crm.system.service.UserService;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.Serializable;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements UserService {

    
    private final OSSUtil ossUtil;

    @Override
    public IPage<SysUser> selectSysByPage(long current, long size, SysUser sysUser) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(sysUser.getUsername()), SysUser::getUsername, sysUser.getUsername())
               .or()
               .like(StringUtils.isNotBlank(sysUser.getPhone()), SysUser::getPhone, sysUser.getPhone());
        IPage<SysUser> result = page(new Page<>(current, size), wrapper);
        result.getRecords().forEach(this::injectAvatarUrl);
        return result;
    }

    @Override
    public SysUser getById(Serializable id) {
        SysUser user = super.getById(id);
        if (user != null) {
            injectAvatarUrl(user);
        }
        return user;
    }

    @Override
    public List<SysUser> list() {
        List<SysUser> users = super.list();
        users.forEach(this::injectAvatarUrl);
        return users;
    }

    @Override
    public boolean saveWithAvatar(SysUser user, MultipartFile file) {
        String objectName = uploadFileToOss(file);
        if (objectName != null) {
            user.setAvatar(objectName);
        }
        return save(user);
    }

    @Override
    public boolean updateWithAvatar(Long id, SysUser user, MultipartFile file) {
        user.setId(id);
        String objectName = uploadFileToOss(file);
        if (objectName != null) {
            user.setAvatar(objectName);
        }
        return updateById(user);
    }

    /**
     * 上传文件到OSS，返回 objectName（用于数据库存储）；无文件或文件为空时返回 null
     */
    private String uploadFileToOss(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        try {
            String originalFilename = file.getOriginalFilename();
            String suffix = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String objectName = "avatars/" + UUID.randomUUID() + suffix;
            return ossUtil.uploadBytesAndReturnName(objectName, file.getBytes());
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * 将 avatar 的 objectName 转换为可访问的预签名 URL
     */
    private void injectAvatarUrl(SysUser user) {
        if (user != null && user.getAvatar() != null && !user.getAvatar().isEmpty()) {
            user.setAvatar(ossUtil.injectUrl(user.getAvatar()));
        }
    }

    @Override
    public SysUser findByUsername(String username) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, username);
        return getOne(wrapper);
    }
}
