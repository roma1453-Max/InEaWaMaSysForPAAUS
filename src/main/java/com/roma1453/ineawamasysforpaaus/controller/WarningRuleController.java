package com.roma1453.ineawamasysforpaaus.controller;

import com.roma1453.ineawamasysforpaaus.common.result.Result;
import com.roma1453.ineawamasysforpaaus.dto.req.RuleConfigReq;
import com.roma1453.ineawamasysforpaaus.entity.WarningRule;
import com.roma1453.ineawamasysforpaaus.serviceface.WarningRuleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 预警规则配置接口
 */
@RestController
@RequestMapping("/warning-rules")
@RequiredArgsConstructor
public class WarningRuleController {

    private final WarningRuleService warningRuleService;

    /**
     * 查询所有规则
     */
    @GetMapping
    public Result<List<WarningRule>> list() {
        return Result.success(warningRuleService.listAll());
    }

    /**
     * 根据 ID 查询规则
     */
    @GetMapping("/{id}")
    public Result<WarningRule> getById(@PathVariable Long id) {
        return Result.success(warningRuleService.getById(id));
    }

    /**
     * 新增规则
     */
    @PostMapping
    public Result<Void> create(@RequestBody @Valid RuleConfigReq req) {
        warningRuleService.create(req);
        return Result.success();
    }

    /**
     * 更新规则（修改阈值、启用/停用等）
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody @Valid RuleConfigReq req) {
        warningRuleService.update(id, req);
        return Result.success();
    }

    /**
     * 启用/停用规则
     */
    @PatchMapping("/{id}/status")
    public Result<Void> changeStatus(@PathVariable Long id, @RequestParam Boolean enabled) {
        warningRuleService.changeStatus(id, enabled);
        return Result.success();
    }

    /**
     * 删除规则
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        warningRuleService.delete(id);
        return Result.success();
    }
}
