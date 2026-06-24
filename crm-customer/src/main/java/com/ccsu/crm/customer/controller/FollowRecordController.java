/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 跟进记录管理控制器
 */
package com.ccsu.crm.customer.controller;

import com.ccsu.crm.common.result.Result;
import com.ccsu.crm.customer.entity.FollowRecord;
import com.ccsu.crm.customer.service.FollowRecordService;
import com.ccsu.crm.customer.vo.FollowRecordVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/follow-records")
@Tag(name = "跟进记录管理", description = "客户跟进记录的增删改查接口")
@RequiredArgsConstructor
public class FollowRecordController {

    private final FollowRecordService followRecordService;

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "查询客户跟进记录", description = "获取某客户的所有跟进记录（按时间倒序，包含客户名称、联系人、跟进人信息）")
    public Result<List<FollowRecordVO>> listByCustomerId(
            @Parameter(description = "客户ID") @PathVariable Long customerId) {
        return Result.success(followRecordService.listByCustomerIdWithDetails(customerId));
    }

    @GetMapping("/byCustomerName")
    @Operation(summary = "根据客户名称查询跟进记录", description = "根据客户名称模糊查询跟进记录（包含客户名称、联系人、跟进人信息）")
    public Result<List<FollowRecordVO>> listByCustomerName(
            @Parameter(description = "客户名称") @RequestParam String customerName) {
        return Result.success(followRecordService.listByCustomerNameWithDetails(customerName));
    }

    @GetMapping("/pending")
    @Operation(summary = "查询待跟进记录", description = "查询当前登录用户的待跟进记录（包含客户名称、联系人、跟进人信息）")
    public Result<List<FollowRecordVO>> listPending(
            @Parameter(description = "跟进人ID") @RequestParam Long followerId) {
        return Result.success(followRecordService.listPendingWithDetails(followerId));
    }

    @PostMapping
    @Operation(summary = "新增跟进记录", description = "创建一条新的跟进记录")
    public Result<Boolean> insert(@Parameter(description = "跟进记录信息") @RequestBody FollowRecord record) {
        return Result.success(followRecordService.save(record));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新跟进记录", description = "根据ID更新跟进记录")
    public Result<Boolean> updateById(
            @Parameter(description = "记录ID") @PathVariable Long id,
            @Parameter(description = "跟进记录信息") @RequestBody FollowRecord record) {
        record.setId(id);
        return Result.success(followRecordService.updateById(record));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除跟进记录", description = "根据ID删除跟进记录")
    public Result<Boolean> removeById(
            @Parameter(description = "记录ID") @PathVariable Long id) {
        return Result.success(followRecordService.removeById(id));
    }
}
