/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 公海池回收规则管理控制器
 */
package com.ccsu.crm.customer.controller;

import com.ccsu.crm.common.result.Result;
import com.ccsu.crm.customer.entity.PoolRule;
import com.ccsu.crm.customer.service.PoolRuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pool-rules")
@Tag(name = "公海池规则管理", description = "公海池回收规则的增删改查及执行接口")
public class PoolRuleController {

    @Autowired
    private PoolRuleService poolRuleService;

    @GetMapping
    @Operation(summary = "查询所有规则", description = "获取所有公海池回收规则")
    public Result<List<PoolRule>> listAll() {
        return Result.success(poolRuleService.list());
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询单个规则", description = "根据ID获取规则详情")
    public Result<PoolRule> getById(
            @Parameter(description = "规则ID") @PathVariable Long id) {
        return Result.success(poolRuleService.getById(id));
    }

    @PostMapping
    @Operation(summary = "新增规则", description = "创建新的公海池回收规则")
    public Result<Boolean> insert(@Parameter(description = "规则信息") @RequestBody PoolRule poolRule) {
        return Result.success(poolRuleService.save(poolRule));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新规则", description = "根据ID更新规则信息")
    public Result<Boolean> updateById(
            @Parameter(description = "规则ID") @PathVariable Long id,
            @Parameter(description = "规则信息") @RequestBody PoolRule poolRule) {
        poolRule.setId(id);
        return Result.success(poolRuleService.updateById(poolRule));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除规则", description = "根据ID删除规则")
    public Result<Boolean> removeById(
            @Parameter(description = "规则ID") @PathVariable Long id) {
        return Result.success(poolRuleService.removeById(id));
    }

    @PostMapping("/execute")
    @Operation(summary = "执行公海回收", description = "根据启用规则手动执行公海池回收")
    public Result<Boolean> executeRecycle() {
        return Result.success(poolRuleService.executeRecycle());
    }
}
