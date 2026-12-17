package com.roma1453.ineawamasysforpaaus.serviceface;

import com.roma1453.ineawamasysforpaaus.dto.req.DisposalReq;
import com.roma1453.ineawamasysforpaaus.dto.resp.WarningRecordResp;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;

public interface WarningRecordService {
    Page<WarningRecordResp> page(Long studentId, Long ruleId, Integer status, LocalDate startDate, LocalDate endDate, Integer pageNum, Integer pageSize);
    WarningRecordResp getById(Long id);
    void disposal(Long id, DisposalReq req);
    List<?> listDisposals(Long id);

    // 手动/定时触发预警引擎
    void runEngine();
}
