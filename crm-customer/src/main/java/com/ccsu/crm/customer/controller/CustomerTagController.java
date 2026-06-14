/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 客户标签管理控制器
 */
package com.ccsu.crm.customer.controller;

import com.ccsu.crm.common.result.Result;
import com.ccsu.crm.customer.dto.BatchTagDTO;
import com.ccsu.crm.customer.entity.CustomerTag;
import com.ccsu.crm.customer.service.CustomerTagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/customer-tags")
@Tag(name = "客户标签管理", description = "客户标签的增删改查接口")
public class CustomerTagController {

    @Autowired
    private CustomerTagService customerTagService;

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "查询客户标签", description = "获取某客户的所有标签")
    public Result<List<CustomerTag>> listByCustomerId(
            @Parameter(description = "客户ID") @PathVariable Long customerId) {
        return Result.success(customerTagService.listByCustomerId(customerId));
    }

    @PostMapping("/batch")
    @Operation(summary = "批量添加标签", description = "为客户批量添加标签")
    public Result<Boolean> batchAddTags(
            @Parameter(description = "批量标签请求") @RequestBody BatchTagDTO dto) {
        return Result.success(customerTagService.batchAddTags(dto.getCustomerId(), dto.getTagNames()));
    }

    @DeleteMapping("/batch")
    @Operation(summary = "批量删除标签", description = "为客户批量删除标签")
    public Result<Boolean> batchRemoveTags(
            @Parameter(description = "批量标签请求") @RequestBody BatchTagDTO dto) {
        return Result.success(customerTagService.batchRemoveTags(dto.getCustomerId(), dto.getTagNames()));
    }
}
