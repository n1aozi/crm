/**
 * @author hellowolrd  2026/06/25 17:30
 * @description: 权限变更事件，用于在事务提交后异步发送权限变更消息到 RabbitMQ
 */
package com.ccsu.crm.auth.event;

import com.ccsu.crm.common.mq.dto.PermissionChangeEventDto;
import org.springframework.context.ApplicationEvent;

/**
 * 权限变更事件
 * 携带 PermissionChangeEventDto，在事务提交后由 PermissionChangeEventPublisher 监听并发送到 RabbitMQ
 */
public class PermissionChangeEvent extends ApplicationEvent {

    private static final long serialVersionUID = 1L;

    private final PermissionChangeEventDto dto;

    public PermissionChangeEvent(Object source, PermissionChangeEventDto dto) {
        super(source);
        this.dto = dto;
    }

    public PermissionChangeEventDto getDto() {
        return dto;
    }
}
