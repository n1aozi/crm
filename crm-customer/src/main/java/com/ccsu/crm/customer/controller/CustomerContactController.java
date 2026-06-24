/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 联系人管理控制器
 */
package com.ccsu.crm.customer.controller;

import com.ccsu.crm.common.result.Result;
import com.ccsu.crm.customer.entity.CustomerContact;
import com.ccsu.crm.customer.service.CustomerContactService;
import com.ccsu.crm.customer.vo.CustomerContactVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/contacts")
@Tag(name = "联系人管理", description = "客户联系人的增删改查接口")
@RequiredArgsConstructor
public class CustomerContactController {

    private final CustomerContactService customerContactService;

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "查询客户联系人", description = "获取某客户的所有联系人列表（包含客户名称）")
    public Result<List<CustomerContactVO>> listByCustomerId(
            @Parameter(description = "客户ID") @PathVariable Long customerId) {
        return Result.success(customerContactService.listByCustomerIdWithDetails(customerId));
    }

    @PostMapping
    @Operation(summary = "新增联系人", description = "为客户添加联系人")
    public Result<Boolean> insert(@Parameter(description = "联系人信息") @RequestBody CustomerContact contact) {
        return Result.success(customerContactService.save(contact));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新联系人", description = "根据ID更新联系人信息")
    public Result<Boolean> updateById(
            @Parameter(description = "联系人ID") @PathVariable Long id,
            @Parameter(description = "联系人信息") @RequestBody CustomerContact contact) {
        contact.setId(id);
        return Result.success(customerContactService.updateById(contact));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除联系人", description = "根据ID删除联系人")
    public Result<Boolean> removeById(
            @Parameter(description = "联系人ID") @PathVariable Long id) {
        return Result.success(customerContactService.removeById(id));
    }

    @PostMapping("/{id}/set-primary")
    @Operation(summary = "设为主联系人", description = "将指定联系人设为主联系人")
    public Result<Boolean> setPrimary(
            @Parameter(description = "联系人ID") @PathVariable Long id) {
        return Result.success(customerContactService.setPrimary(id));
    }
}
