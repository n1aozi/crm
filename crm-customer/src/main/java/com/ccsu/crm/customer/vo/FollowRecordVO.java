/**
 * @author hellowolrd  2026-06-24 10:00:00
 * @description: 跟进记录VO（包含关联信息）
 */
package com.ccsu.crm.customer.vo;

import com.ccsu.crm.customer.entity.FollowRecord;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "跟进记录VO")
public class FollowRecordVO extends FollowRecord {

    @Schema(description = "客户名称")
    private String customerName;

    @Schema(description = "联系人名称")
    private String contactName;

    @Schema(description = "跟进人名称")
    private String followerName;
}
