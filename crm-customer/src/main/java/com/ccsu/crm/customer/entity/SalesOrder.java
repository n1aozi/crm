/**
 * @author hellowolrd  2026-06-22 15:30:00
 * @description: 销售订单实体
 */
package com.ccsu.crm.customer.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("sales_order")
@Schema(name = "SalesOrder", description = "销售订单实体")
public class SalesOrder {

    @TableId(type = IdType.AUTO)
    @Schema(description = "订单ID", example = "1")
    private Long id;

    @TableField("customer_id")
    @Schema(description = "客户ID", example = "1")
    private Long customerId;

    @TableField("order_amount")
    @Schema(description = "订单金额", example = "85000.00")
    private BigDecimal orderAmount;

    @TableField("order_date")
    @Schema(description = "订单日期", example = "2026-06-01")
    private LocalDate orderDate;

    @Schema(description = "订单状态（0=待确认, 1=已完成, 2=已取消）", example = "1")
    private Integer status;

    @Schema(description = "备注", example = "CRM系统基础版")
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
