package com.roma1453.ineawamasysforpaaus.engine.strategy;

import com.roma1453.ineawamasysforpaaus.entity.WarningRule;

/**
 * 指标计算策略接口
 */
public interface IndicatorStrategy {

    /**
     * 获取该策略对应的规则编码（如: CONTINUOUS_DAYS）
     */
    String getRuleCode();

    /**
     * 计算该学生的实际指标值
     * @param studentId 学生ID
     * @param rule 预警规则（包含阈值等配置）
     * @return 实际计算出的值（如：连续未锻炼天数、运动频率等）
     */
    Double calculate(Long studentId, WarningRule rule);
}
