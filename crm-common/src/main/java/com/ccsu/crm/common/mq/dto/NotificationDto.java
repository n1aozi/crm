/**
 * @author hellowolrd  2026/06/25 14:30
 * @description: 通知消息DTO
 */
package com.ccsu.crm.common.mq.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDto implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 通知类型
     */
    private String type;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 通知内容
     */
    private String content;

    /**
     * 模板
     */
    private String template;
}
