/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 客户画像实体
 */
package com.ccsu.crm.customer.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("customer_profile")
@Schema(name = "CustomerProfile", description = "客户画像实体")
public class CustomerProfile {

    @TableId(type = IdType.AUTO)
    @Schema(description = "画像ID", example = "1")
    private Long id;

    @TableField("customer_id")
    @Schema(description = "客户ID", example = "1")
    private Long customerId;

    @TableField("consumption_preference")
    @Schema(description = "消费偏好（JSON）", example = "{\"budget\": \"10-50万\"}")
    private String consumptionPreference;

    @TableField("activity_score")
    @Schema(description = "活跃度评分", example = "90")
    private Integer activityScore;

    @TableField("value_score")
    @Schema(description = "价值评分", example = "95")
    private Integer valueScore;

    @TableField("behavior_data")
    @Schema(description = "行为数据（JSON）", example = "{\"visitCount\": 28}")
    private String behaviorData;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
