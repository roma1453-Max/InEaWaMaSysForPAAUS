package com.roma1453.ineawamasysforpaaus.serviceimpl;

import com.roma1453.ineawamasysforpaaus.dto.resp.DashboardStatResp;
import com.roma1453.ineawamasysforpaaus.repository.*;
import com.roma1453.ineawamasysforpaaus.serviceface.StatService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatServiceImpl implements StatService {

    private final StudentRepository studentRepository;
    private final WarningRecordRepository warningRecordRepository;
    // 如有需要可注入其他 Repository

    @Override
    public DashboardStatResp.Overview overview() {
        DashboardStatResp.Overview overview = new DashboardStatResp.Overview();
        // 统计数据总数
        overview.setTotalStudents(studentRepository.count());
        overview.setTotalWarnings(warningRecordRepository.count());

        // 待处置预警数量（假设 status=0 表示待处置）
         overview.setPendingWarnings(warningRecordRepository.countByStatus(0));

        // 今日新增预警
        overview.setTodayWarnings(warningRecordRepository.countByCreateTimeAfter(LocalDate.now().atStartOfDay()));

        return overview;
    }

    @Override
    public List<DashboardStatResp.TrendItem> warningTrend(LocalDate startDate, LocalDate endDate) {
        // 后续可通过自定义 SQL / Projection 查询出每天（或每月）的预警数量
        return null;
    }

    @Override
    public List<DashboardStatResp.NameValue> ruleDistribution() {
        // 根据规则ID进行 GROUP BY 统计
        return null;
    }

    @Override
    public List<DashboardStatResp.NameValue> deptRanking(Integer top) {
        // 按学院统计预警人数并排序
        return null;
    }

    @Override
    public Map<String, Long> disposalStatus() {
        // 统计：待处置、已处置、已忽略 的数量
        return null;
    }

    @Override
    public List<DashboardStatResp.NameValue> sportFrequency() {
        // 统计学生的运动频率分布
        return null;
    }
}
