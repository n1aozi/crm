/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 客户画像管理控制器
 */
package com.ccsu.crm.customer.controller;

import com.ccsu.crm.common.result.Result;
import com.ccsu.crm.customer.entity.CustomerProfile;
import com.ccsu.crm.customer.service.CustomerProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/customer-profiles")
@Tag(name = "客户画像管理", description = "客户画像的查询和更新接口")
public class CustomerProfileController {

    @Autowired
    private CustomerProfileService customerProfileService;

    @GetMapping("/{customerId}")
    @Operation(summary = "查询客户画像", description = "根据客户ID查询画像信息")
    public Result<CustomerProfile> getByCustomerId(
            @Parameter(description = "客户ID") @PathVariable Long customerId) {
        return Result.success(customerProfileService.getByCustomerId(customerId));
    }

    @PostMapping
    @Operation(summary = "新增或更新画像", description = "为客户新增或更新画像信息")
    public Result<Boolean> saveOrUpdate(
            @Parameter(description = "画像信息") @RequestBody CustomerProfile profile) {
        return Result.success(customerProfileService.saveOrUpdateByCustomerId(profile));
    }
}
