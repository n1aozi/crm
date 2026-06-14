/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 批量标签操作DTO
 */
package com.ccsu.crm.customer.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "批量标签操作请求")
public class BatchTagDTO {

    @Schema(description = "客户ID", example = "1")
    private Long customerId;

    @Schema(description = "标签名称列表", example = "[\"大客户\", \"高意向\"]")
    private List<String> tagNames;
}
