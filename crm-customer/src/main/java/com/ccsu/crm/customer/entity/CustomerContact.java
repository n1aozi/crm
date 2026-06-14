/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 联系人实体
 */
package com.ccsu.crm.customer.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("customer_contact")
@Schema(name = "CustomerContact", description = "联系人实体")
public class CustomerContact {

    @TableId(type = IdType.AUTO)
    @Schema(description = "联系人ID", example = "1")
    private Long id;

    @TableField("customer_id")
    @Schema(description = "客户ID", example = "1")
    private Long customerId;

    @TableField("contact_name")
    @Schema(description = "联系人姓名", example = "刘经理")
    private String contactName;

    @Schema(description = "电话", example = "13900001001")
    private String phone;

    @Schema(description = "邮箱", example = "liu@youjixian.com")
    private String email;

    @Schema(description = "职位", example = "技术总监")
    private String position;

    @TableField("is_primary")
    @Schema(description = "是否主联系人 0=否 1=是", example = "1")
    private Integer isPrimary;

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
