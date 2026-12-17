package com.roma1453.ineawamasysforpaaus.engine.strategy;

import com.roma1453.ineawamasysforpaaus.entity.FitnessTest;
import com.roma1453.ineawamasysforpaaus.entity.WarningRule;
import com.roma1453.ineawamasysforpaaus.repository.FitnessTestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ScoreFluctuationStrategy implements IndicatorStrategy {

    private final FitnessTestRepository fitnessTestRepository;

    @Override
    public String getRuleCode() {
        return "SCORE_FLUCTUATION"; // 成绩波动预警
    }

    @Override
    public Double calculate(Long studentId, WarningRule rule) {
        // 获取该学生所有的体测成绩（已按学期倒序）
        List<FitnessTest> tests = fitnessTestRepository.findByStudentIdOrderBySemesterDesc(studentId);

        if (tests == null || tests.size() < 2) {
            return 0.0; // 只有一次或没有成绩，不计算波动
        }

        // 最近一次成绩与上一次成绩的差值 (如果是下降，这里会是个正数，代表下降了X分)
        Double latestScore = tests.get(0).getTotalScore();
        Double previousScore = tests.get(1).getTotalScore();

        if (latestScore == null || previousScore == null) return 0.0;

        // 如果下降了，返回下降的分值
        return previousScore - latestScore;
    }
}
