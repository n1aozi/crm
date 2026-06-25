/**
 * @author hellowolrd  2026/06/25 17:30
 * @description: 头像上传事件，用于在事务提交后异步发送头像上传任务消息到 RabbitMQ
 */
package com.ccsu.crm.system.event;

import com.ccsu.crm.common.mq.dto.AvatarUploadTaskDto;
import org.springframework.context.ApplicationEvent;

/**
 * 头像上传事件
 * 携带 AvatarUploadTaskDto，在事务提交后由 AvatarUploadEventPublisher 监听并发送到 RabbitMQ
 */
public class AvatarUploadEvent extends ApplicationEvent {

    private static final long serialVersionUID = 1L;

    private final AvatarUploadTaskDto dto;

    public AvatarUploadEvent(Object source, AvatarUploadTaskDto dto) {
        super(source);
        this.dto = dto;
    }

    public AvatarUploadTaskDto getDto() {
        return dto;
    }
}
