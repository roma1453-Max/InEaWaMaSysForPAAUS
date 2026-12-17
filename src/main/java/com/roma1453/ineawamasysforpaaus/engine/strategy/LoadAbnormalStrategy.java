package com.roma1453.ineawamasysforpaaus.engine.strategy;

import com.roma1453.ineawamasysforpaaus.entity.SportRecord;
import com.roma1453.ineawamasysforpaaus.entity.WarningRule;
import com.roma1453.ineawamasysforpaaus.repository.SportRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class LoadAbnormalStrategy implements IndicatorStrategy {

    private final SportRecordRepository sportRecordRepository;

    @Override
    public String getRuleCode() {
        return "LOAD_ABNORMAL"; // 运动负荷异常预警
    }

    @Override
    public Double calculate(Long studentId, WarningRule rule) {
        // 获取该学生最近的一次运动记录，判断单次负荷（如卡路里）是否远超阈值
        SportRecord lastRecord = sportRecordRepository.findFirstByStudentIdOrderBySportDateDesc(studentId);

        if (lastRecord == null || lastRecord.getCalorie() == null) {
            return 0.0;
        }

        // 直接返回最近一次的运动负荷（卡路里）
        return lastRecord.getCalorie();
    }
}
