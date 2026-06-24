/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 客户管理控制器
 */
package com.ccsu.crm.customer.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ccsu.crm.common.annotation.RequiresPermission;
import com.ccsu.crm.common.constant.Permissions;
import com.ccsu.crm.common.result.Result;
import com.ccsu.crm.customer.entity.Customer;
import com.ccsu.crm.customer.service.CustomerService;
import com.ccsu.crm.customer.vo.CustomerDetailVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/customers")
@Tag(name = "客户管理", description = "客户的增删改查及业务操作接口")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping("/page")
    @Operation(summary = "分页查询客户列表", description = "支持按名称、行业、来源、等级、地区、状态、负责人筛选")
    public Result<IPage<Customer>> selectCustomerByPage(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") long size,
            @Parameter(description = "查询条件") Customer customer) {
        return Result.success(customerService.selectCustomerByPage(current, size, customer));
    }

    @GetMapping("/list")
    @Operation(summary = "获取所有客户列表", description = "用于下拉选择等场景")
    public Result<List<Customer>> listAllCustomers() {
        return Result.success(customerService.list());
    }

    @GetMapping("/pool/page")
    @Operation(summary = "分页查询公海池客户", description = "查询状态为公海的客户列表")
    public Result<IPage<Customer>> selectPoolCustomers(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") long size,
            @Parameter(description = "查询条件") Customer customer) {
        return Result.success(customerService.selectPoolCustomers(current, size, customer));
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询客户详情", description = "获取客户详细信息，包含负责人、联系人、标签")
    public Result<CustomerDetailVO> getCustomerDetail(
            @Parameter(description = "客户ID") @PathVariable Long id) {
        CustomerDetailVO detail = customerService.getCustomerDetail(id);
        if (detail == null) {
            return Result.error("客户不存在");
        }
        return Result.success(detail);
    }

    @PostMapping
    @Operation(summary = "新增客户", description = "创建一个新的客户")
    @RequiresPermission(Permissions.CUSTOMER_ADD)
    public Result<Boolean> insert(@Parameter(description = "客户信息") @RequestBody Customer customer) {
        return Result.success(customerService.save(customer));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新客户", description = "根据客户ID更新客户信息")
    @RequiresPermission(Permissions.CUSTOMER_EDIT)
    public Result<Boolean> updateById(
            @Parameter(description = "客户ID") @PathVariable Long id,
            @Parameter(description = "客户信息") @RequestBody Customer customer) {
        customer.setId(id);
        return Result.success(customerService.updateById(customer));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除客户", description = "根据客户ID逻辑删除客户")
    @RequiresPermission(Permissions.CUSTOMER_DELETE)
    public Result<Boolean> removeById(
            @Parameter(description = "客户ID") @PathVariable Long id) {
        return Result.success(customerService.removeById(id));
    }

    @PostMapping("/{id}/assign")
    @Operation(summary = "分配负责人", description = "为客户分配负责人")
    @RequiresPermission(Permissions.CUSTOMER_ASSIGN)
    public Result<Boolean> assignOwner(
            @Parameter(description = "客户ID") @PathVariable Long id,
            @Parameter(description = "负责人ID") @RequestParam Long ownerId) {
        return Result.success(customerService.assignOwner(id, ownerId));
    }

    @PostMapping("/{id}/transfer")
    @Operation(summary = "转让客户", description = "将客户转让给其他负责人")
    @RequiresPermission(Permissions.CUSTOMER_TRANSFER)
    public Result<Boolean> transferCustomer(
            @Parameter(description = "客户ID") @PathVariable Long id,
            @Parameter(description = "新负责人ID") @RequestParam Long newOwnerId) {
        return Result.success(customerService.transferCustomer(id, newOwnerId));
    }

    @PostMapping("/{id}/to-pool")
    @Operation(summary = "放入公海池", description = "将客户放入公海池")
    @RequiresPermission(Permissions.CUSTOMER_POOL)
    public Result<Boolean> toPool(
            @Parameter(description = "客户ID") @PathVariable Long id) {
        return Result.success(customerService.toPool(id));
    }

    @PostMapping("/claim")
    @Operation(summary = "领取公海客户", description = "从公海池领取客户")
    public Result<Boolean> claimCustomer(
            @Parameter(description = "客户ID") @RequestParam Long customerId,
            @Parameter(description = "领取人ID") @RequestParam Long ownerId) {
        return Result.success(customerService.claimCustomer(customerId, ownerId));
    }
}
