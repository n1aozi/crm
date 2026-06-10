package com.ccsu.crm.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author hellowolrd  2026/06/10 10:30
 * @description: 通用消息DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageDto<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 消息ID
     */
    private String messageId;

    /**
     * 事件类型
     */
    private String eventType;

    /**
     * 时间戳
     */
    private Long timestamp;

    /**
     * 来源服务
     */
    private String source;

    /**
     * 消息数据
     */
    private T data;
}
