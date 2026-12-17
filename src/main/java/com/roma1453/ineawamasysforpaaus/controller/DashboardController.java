package com.roma1453.ineawamasysforpaaus.controller;

import com.roma1453.ineawamasysforpaaus.common.result.Result;
import com.roma1453.ineawamasysforpaaus.dto.resp.DashboardStatResp;
import com.roma1453.ineawamasysforpaaus.serviceface.StatService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 统计报表 / 首页大屏接口
 */
@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final StatService statService;

    /**
     * 首页概览：学生数、预警总数、待处置数、今日新增预警等
     */
    @GetMapping("/overview")
    public Result<DashboardStatResp.Overview> overview() {
        return Result.success(statService.overview());
    }

    /**
     * 预警趋势（按日期统计）
     */
    @GetMapping("/warning-trend")
    public Result<List<DashboardStatResp.TrendItem>> warningTrend(
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return Result.success(statService.warningTrend(startDate, endDate));
    }

    /**
     * 各类预警规则占比
     */
    @GetMapping("/rule-distribution")
    public Result<List<DashboardStatResp.NameValue>> ruleDistribution() {
        return Result.success(statService.ruleDistribution());
    }

    /**
     * 各学院/班级预警人数排名
     */
    @GetMapping("/dept-ranking")
    public Result<List<DashboardStatResp.NameValue>> deptRanking(
            @RequestParam(defaultValue = "10") Integer top) {
        return Result.success(statService.deptRanking(top));
    }

    /**
     * 预警处置状态统计（待处置/已处置/已忽略）
     */
    @GetMapping("/disposal-status")
    public Result<Map<String, Long>> disposalStatus() {
        return Result.success(statService.disposalStatus());
    }

    /**
     * 学生运动频率分布（用于图表）
     */
    @GetMapping("/sport-frequency")
    public Result<List<DashboardStatResp.NameValue>> sportFrequency() {
        return Result.success(statService.sportFrequency());
    }
}
