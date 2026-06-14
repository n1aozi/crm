/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 客户标签实体
 */
package com.ccsu.crm.customer.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("customer_tag")
@Schema(name = "CustomerTag", description = "客户标签实体")
public class CustomerTag {

    @TableId(type = IdType.AUTO)
    @Schema(description = "标签ID", example = "1")
    private Long id;

    @TableField("customer_id")
    @Schema(description = "客户ID", example = "1")
    private Long customerId;

    @TableField("tag_name")
    @Schema(description = "标签名", example = "大客户")
    private String tagName;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
