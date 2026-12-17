package com.roma1453.ineawamasysforpaaus.engine.strategy;

import com.roma1453.ineawamasysforpaaus.entity.WarningRule;
import com.roma1453.ineawamasysforpaaus.repository.SportRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class FrequencyStrategy implements IndicatorStrategy {

    private final SportRecordRepository sportRecordRepository;

    @Override
    public String getRuleCode() {
        return "FREQUENCY"; // 运动频率过低预警
    }

    @Override
    public Double calculate(Long studentId, WarningRule rule) {
        // 假设统计最近 7 天的运动次数 (可根据规则配置动态调整)
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(7);

        long count = sportRecordRepository.countByStudentIdAndSportDateBetween(studentId, startDate, endDate);

        // 返回近 7 天的运动次数（次数越少越容易触发预警）
        return (double) count;
    }
}
