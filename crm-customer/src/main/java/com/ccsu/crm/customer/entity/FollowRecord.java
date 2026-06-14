/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 跟进记录实体
 */
package com.ccsu.crm.customer.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("follow_record")
@Schema(name = "FollowRecord", description = "跟进记录实体")
public class FollowRecord {

    @TableId(type = IdType.AUTO)
    @Schema(description = "记录ID", example = "1")
    private Long id;

    @TableField("customer_id")
    @Schema(description = "客户ID", example = "1")
    private Long customerId;

    @TableField("follow_way")
    @Schema(description = "跟进方式：电话/微信/拜访/邮件", example = "拜访")
    private String followWay;

    @Schema(description = "跟进内容", example = "上门演示系统功能")
    private String content;

    @TableField("next_plan")
    @Schema(description = "下次跟进计划", example = "准备定制化方案并报价")
    private String nextPlan;

    @TableField("follow_time")
    @Schema(description = "跟进时间")
    private LocalDateTime followTime;

    @TableField("next_follow_time")
    @Schema(description = "下次计划跟进时间")
    private LocalDateTime nextFollowTime;

    @TableField("follower_id")
    @Schema(description = "跟进人ID，关联sys_user", example = "2")
    private Long followerId;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @TableLogic
    @Schema(description = "删除标识（0未删除，1已删除）", example = "0")
    private Integer deleted;
}
