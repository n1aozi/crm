/**
 * @author hellowolrd  2026-06-24 10:00:00
 * @description: 联系人VO（包含客户名称）
 */
package com.ccsu.crm.customer.vo;

import com.ccsu.crm.customer.entity.CustomerContact;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "联系人VO")
public class CustomerContactVO extends CustomerContact {

    @Schema(description = "客户名称")
    private String customerName;
}