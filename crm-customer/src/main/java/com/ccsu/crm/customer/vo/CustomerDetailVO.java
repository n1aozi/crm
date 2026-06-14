/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 客户详情VO
 */
package com.ccsu.crm.customer.vo;

import com.ccsu.crm.customer.entity.CustomerContact;
import com.ccsu.crm.customer.feign.dto.SysUserDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "客户详情")
public class CustomerDetailVO {

    @Schema(description = "客户ID")
    private Long id;

    @Schema(description = "客户名称")
    private String customerName;

    @Schema(description = "行业")
    private String industry;

    @Schema(description = "来源")
    private String source;

    @Schema(description = "等级1-5")
    private Integer level;

    @Schema(description = "地区")
    private String region;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "客户评分")
    private Integer score;

    @Schema(description = "负责人信息")
    private SysUserDTO owner;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "联系人列表")
    private List<CustomerContact> contacts;

    @Schema(description = "标签列表")
    private List<String> tags;

    @Schema(description = "进入公海池时间")
    private LocalDateTime intoPoolTime;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
