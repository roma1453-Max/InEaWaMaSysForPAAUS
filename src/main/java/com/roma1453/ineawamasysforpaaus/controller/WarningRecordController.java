package com.roma1453.ineawamasysforpaaus.controller;

import com.roma1453.ineawamasysforpaaus.common.result.Result;
import com.roma1453.ineawamasysforpaaus.dto.req.DisposalReq;
import com.roma1453.ineawamasysforpaaus.dto.resp.WarningRecordResp;
import com.roma1453.ineawamasysforpaaus.serviceface.WarningRecordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * 预警记录查看及处置接口
 */
@RestController
@RequestMapping("/warning-records")
@RequiredArgsConstructor
public class WarningRecordController {

    private final WarningRecordService warningRecordService;

    /**
     * 分页查询预警记录（可按学生、规则、状态、时间范围过滤）
     */
    @GetMapping
    public Result<Page<WarningRecordResp>> page(
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long ruleId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(
                warningRecordService.page(studentId, ruleId, status, startDate, endDate, pageNum, pageSize));
    }

    /**
     * 查询预警记录详情
     */
    @GetMapping("/{id}")
    public Result<WarningRecordResp> getById(@PathVariable Long id) {
        return Result.success(warningRecordService.getById(id));
    }

    /**
     * 提交预警处置（辅导员反馈处理情况）
     */
    @PostMapping("/{id}/disposal")
    public Result<Void> disposal(@PathVariable Long id, @RequestBody @Valid DisposalReq req) {
        warningRecordService.disposal(id, req);
        return Result.success();
    }

    /**
     * 查询某条预警的处置历史
     */
    @GetMapping("/{id}/disposals")
    public Result<?> listDisposals(@PathVariable Long id) {
        return Result.success(warningRecordService.listDisposals(id));
    }

    /**
     * 手动触发预警引擎（调试/重算用）
     */
    @PostMapping("/engine/run")
    public Result<Void> runEngine() {
        warningRecordService.runEngine();
        return Result.success();
    }
}
