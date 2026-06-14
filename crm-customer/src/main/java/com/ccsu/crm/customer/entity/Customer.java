/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 客户信息实体
 */
package com.ccsu.crm.customer.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("customer")
@Schema(name = "Customer", description = "客户信息实体")
public class Customer {

    @TableId(type = IdType.AUTO)
    @Schema(description = "客户ID", example = "1")
    private Long id;

    @TableField("customer_name")
    @Schema(description = "客户名称", example = "湖南优极限科技有限公司")
    private String customerName;

    @Schema(description = "行业", example = "软件和信息技术服务业")
    private String industry;

    @Schema(description = "来源：官网咨询/电话/推荐/校企合作等", example = "官网咨询")
    private String source;

    @Schema(description = "等级1-5", example = "5")
    private Integer level;

    @Schema(description = "地区", example = "湖南省长沙市")
    private String region;

    @Schema(description = "状态（0=无效, 1=有效, 2=公海）", example = "1")
    private Integer status;

    @Schema(description = "客户评分", example = "95")
    private Integer score;

    @TableField("owner_id")
    @Schema(description = "负责人ID，关联sys_user", example = "2")
    private Long ownerId;

    @TableField("into_pool_time")
    @Schema(description = "进入公海池时间")
    private LocalDateTime intoPoolTime;

    @Schema(description = "备注", example = "重点客户，合作意愿强")
    private String remark;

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
