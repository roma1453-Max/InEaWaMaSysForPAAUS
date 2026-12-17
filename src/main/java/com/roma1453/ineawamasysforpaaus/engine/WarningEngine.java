package com.roma1453.ineawamasysforpaaus.engine;

import com.roma1453.ineawamasysforpaaus.entity.Student;
import com.roma1453.ineawamasysforpaaus.entity.WarningRecord;
import com.roma1453.ineawamasysforpaaus.entity.WarningRule;
import com.roma1453.ineawamasysforpaaus.engine.factory.StrategyFactory;
import com.roma1453.ineawamasysforpaaus.engine.strategy.IndicatorStrategy;
import com.roma1453.ineawamasysforpaaus.repository.StudentRepository;
import com.roma1453.ineawamasysforpaaus.repository.WarningRecordRepository;
import com.roma1453.ineawamasysforpaaus.repository.WarningRuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预警引擎主类
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WarningEngine {

    private final StudentRepository studentRepository;
    private final WarningRuleRepository warningRuleRepository;
    private final WarningRecordRepository warningRecordRepository;
    private final StrategyFactory strategyFactory;

    /**
     * 执行预警扫描（由定时任务或手动触发调用）
     */
    public void execute() {
        log.info("========== 预警引擎开始扫描 ==========");
        long startTime = System.currentTimeMillis();

        // 1. 获取所有启用的预警规则
        List<WarningRule> rules = warningRuleRepository.findByEnabledTrue();
        if (rules.isEmpty()) {
            log.info("没有启用的预警规则，扫描结束");
            return;
        }

        // 2. 获取所有在校学生 (这里假设 status = 1 为在校)
        // 实际数据量大时，应使用分页流式处理，避免 OOM
        List<Student> students = studentRepository.findAll();

        int warningCount = 0;
        // 3. 遍历所有学生，针对每条规则进行计算
        for (Student student : students) {
            for (WarningRule rule : rules) {
                try {
                    IndicatorStrategy strategy = strategyFactory.getStrategy(rule.getRuleCode());
                    if (strategy == null) {
                        log.warn("未找到对应的计算策略: {}", rule.getRuleCode());
                        continue;
                    }

                    // 计算指标实际值
                    Double actualValue = strategy.calculate(student.getId(), rule);

                    // 判断是否触发预警（此处以实际值 > 阈值为例，具体取决于规则定义）
                    // 比如：连续未锻炼天数(actualValue) > 阈值(threshold) => 触发预警
                    if (actualValue != null && actualValue > rule.getThreshold()) {
                        // 4. 防重复触发：检查最近3天内是否已生成过相同的预警
                        WarningRecord lastRecord = warningRecordRepository
                                .findFirstByStudentIdAndRuleIdOrderByWarningTimeDesc(student.getId(), rule.getId());

                        if (lastRecord != null && lastRecord.getWarningTime().isAfter(LocalDateTime.now().minusDays(3))) {
                            continue; // 3天内已有预警，跳过
                        }

                        // 5. 生成预警记录
                        WarningRecord record = new WarningRecord();
                        record.setStudentId(student.getId());
                        record.setRuleId(rule.getId());
                        record.setActualValue(actualValue);
                        record.setStatus(0); // 0-待处置
                        record.setWarningTime(LocalDateTime.now());
                        record.setWarningMessage(String.format("触发了【%s】预警：当前指标值为 %.2f，超过阈值 %.2f",
                                rule.getRuleName(), actualValue, rule.getThreshold()));

                        warningRecordRepository.save(record);
                        warningCount++;
                    }
                } catch (Exception e) {
                    log.error("扫描学生[{}]规则[{}]时发生异常", student.getId(), rule.getRuleCode(), e);
                }
            }
        }

        long cost = System.currentTimeMillis() - startTime;
        log.info("========== 预警引擎扫描结束，共产生 {} 条预警，耗时 {} ms ==========", warningCount, cost);
    }
}
