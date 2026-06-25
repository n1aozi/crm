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
import com.ccsu.crm.common.mq.dto.AvatarUploadTaskDto;
import com.ccsu.crm.common.utils.OSSUtil;
import com.ccsu.crm.system.entity.SysUser;
import com.ccsu.crm.system.event.AvatarUploadEvent;
import com.ccsu.crm.system.mapper.SysUserMapper;
import com.ccsu.crm.system.service.UserService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements UserService {

    
    private final OSSUtil ossUtil;
    private final ApplicationEventPublisher applicationEventPublisher;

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
    @Transactional(rollbackFor = Exception.class)
    public boolean saveWithAvatar(SysUser user, MultipartFile file) {
        // 先保存用户信息（avatar 字段暂空，不调用 uploadFileToOss）
        boolean saved = save(user);
        if (saved && file != null && !file.isEmpty()) {
            sendAvatarUploadTask(user.getId(), file);
        }
        return saved;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateWithAvatar(Long id, SysUser user, MultipartFile file) {
        user.setId(id);
        // 先更新用户信息（avatar 字段暂空，不调用 uploadFileToOss）
        boolean updated = updateById(user);
        if (updated && file != null && !file.isEmpty()) {
            sendAvatarUploadTask(id, file);
        }
        return updated;
    }

    /**
     * 将头像文件保存为临时文件，并发送异步上传消息到 RabbitMQ
     * 消息发送失败不影响业务逻辑
     */
    private void sendAvatarUploadTask(Long userId, MultipartFile file) {
        try {
            // 从原始文件名提取扩展名
            String originalFilename = file.getOriginalFilename();
            String suffix = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            // 保存为临时文件：/tmp/avatar/{UUID}.{suffix}
            File dir = new File("/tmp/avatar");
            if (!dir.exists()) {
                dir.mkdirs();
            }
            File tempFile = new File(dir, UUID.randomUUID() + suffix);
            file.transferTo(tempFile);

            // 构建 AvatarUploadTaskDto
            AvatarUploadTaskDto taskDto = AvatarUploadTaskDto.builder()
                    .userId(userId)
                    .tempFilePath(tempFile.getAbsolutePath())
                    .fileName(originalFilename)
                    .contentType(file.getContentType())
                    .build();

            // 通过 Spring 事件机制发布，事务提交后由 AvatarUploadEventPublisher 监听并发送到 RabbitMQ
            applicationEventPublisher.publishEvent(new AvatarUploadEvent(this, taskDto));
            log.info("头像上传任务事件已发布，userId={}, tempFilePath={}", userId, tempFile.getAbsolutePath());
        } catch (Exception e) {
            // 消息发送失败不影响业务逻辑，仅记录错误日志
            log.error("头像上传任务发送失败，userId={}", userId, e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeById(Serializable id) {
        return super.removeById(id);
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
