package com.roma1453.ineawamasysforpaaus.serviceface;

import com.roma1453.ineawamasysforpaaus.dto.resp.DashboardStatResp;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface StatService {
    DashboardStatResp.Overview overview();
    List<DashboardStatResp.TrendItem> warningTrend(LocalDate startDate, LocalDate endDate);
    List<DashboardStatResp.NameValue> ruleDistribution();
    List<DashboardStatResp.NameValue> deptRanking(Integer top);
    Map<String, Long> disposalStatus();
    List<DashboardStatResp.NameValue> sportFrequency();
}
