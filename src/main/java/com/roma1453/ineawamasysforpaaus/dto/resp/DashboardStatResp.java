package com.roma1453.ineawamasysforpaaus.dto.resp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 首页大屏/统计图表响应 DTO
 * 使用内部类的方式，集中管理各种图表的数据结构
 */
public class DashboardStatResp {

    /**
     * 1. 顶部概览数据
     */
    @Data
    public static class Overview {
        /** 学生总数 */
        private Long totalStudents;
        /** 预警总次数 */
        private Long totalWarnings;
        /** 待处置预警数 */
        private Long pendingWarnings;
        /** 今日新增预警数 */
        private Long todayWarnings;
    }

    /**
     * 2. 折线图数据项（预警趋势）
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TrendItem {
        /** 日期 (如: 2024-05-20) */
        private String date;
        /** 数量 */
        private Long count;
    }

    /**
     * 3. 饼图/柱状图通用数据项
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NameValue {
        /** 名称 (如: 跑步未达标, 计算机学院) */
        private String name;
        /** 数值 (如: 25) */
        private Long value;
    }

    /**
     * 4. 预警处置状态统计
     */
    @Data
    public static class DisposalStatus {
        private Long pendingCount;
        private Long disposedCount;
        private Long ignoredCount;
    }
}
