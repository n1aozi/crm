/**
 * @author hellowolrd  2026/06/25 14:30
 * @description: 数据分析事件消息DTO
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
public class AnalyticsEventDto implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 实体类型
     */
    private String entityType;

    /**
     * 实体ID
     */
    private Long entityId;

    /**
     * 操作动作
     */
    private String action;

    /**
     * 操作人ID
     */
    private Long operatorId;
}
