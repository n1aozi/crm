/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 公海池回收规则实体
 */
package com.ccsu.crm.customer.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("pool_rule")
@Schema(name = "PoolRule", description = "公海池回收规则实体")
public class PoolRule {

    @TableId(type = IdType.AUTO)
    @Schema(description = "规则ID", example = "1")
    private Long id;

    @TableField("rule_name")
    @Schema(description = "规则名称", example = "全部客户30天未跟进回收")
    private String ruleName;

    @TableField("no_follow_days")
    @Schema(description = "未跟进天数", example = "30")
    private Integer noFollowDays;

    @Schema(description = "适用客户等级，NULL表示全部", example = "5")
    private Integer level;

    @Schema(description = "是否启用 0=否 1=是", example = "1")
    private Integer enabled;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
