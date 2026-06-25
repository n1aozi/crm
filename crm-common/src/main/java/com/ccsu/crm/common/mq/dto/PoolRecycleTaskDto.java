/**
 * @author hellowolrd  2026/06/25 14:30
 * @description: 公海池回收任务消息DTO
 */
package com.ccsu.crm.common.mq.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PoolRecycleTaskDto implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 规则ID
     */
    private Long ruleId;

    /**
     * 客户ID列表
     */
    private List<Long> customerIds;

    /**
     * 批次号
     */
    private Integer batchNo;

    /**
     * 总批次数
     */
    private Integer totalBatch;

    /**
     * 截止时间
     */
    private LocalDateTime deadline;

    /**
     * 未跟进天数
     */
    private Integer noFollowDays;
}
