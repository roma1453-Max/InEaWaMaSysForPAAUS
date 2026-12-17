package com.roma1453.ineawamasysforpaaus.engine.strategy;

import com.roma1453.ineawamasysforpaaus.common.utils.DateUtils;
import com.roma1453.ineawamasysforpaaus.entity.SportRecord;
import com.roma1453.ineawamasysforpaaus.entity.WarningRule;
import com.roma1453.ineawamasysforpaaus.repository.SportRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ContinuousDaysStrategy implements IndicatorStrategy {

    private final SportRecordRepository sportRecordRepository;

    @Override
    public String getRuleCode() {
        return "CONTINUOUS_DAYS"; // 连续未锻炼预警
    }

    @Override
    public Double calculate(Long studentId, WarningRule rule) {
        // 获取该学生最近一次运动记录
        SportRecord lastRecord = sportRecordRepository.findFirstByStudentIdOrderBySportDateDesc(studentId);

        if (lastRecord == null || lastRecord.getSportDate() == null) {
            return 999.0; // 没有运动记录，返回一个极大的值直接触发预警
        }

        // 计算最后一次运动日期距今的天数
        return (double) DateUtils.daysFromNow(lastRecord.getSportDate());
    }
}
