package com.roma1453.ineawamasysforpaaus.serviceimpl;

import com.roma1453.ineawamasysforpaaus.common.exception.CustomException;
import com.roma1453.ineawamasysforpaaus.common.result.ResultCode;
import com.roma1453.ineawamasysforpaaus.dto.req.DisposalReq;
import com.roma1453.ineawamasysforpaaus.dto.resp.WarningRecordResp;
import com.roma1453.ineawamasysforpaaus.entity.WarningDisposal;
import com.roma1453.ineawamasysforpaaus.entity.WarningRecord;
import com.roma1453.ineawamasysforpaaus.engine.WarningEngine;
import com.roma1453.ineawamasysforpaaus.repository.WarningDisposalRepository;
import com.roma1453.ineawamasysforpaaus.repository.WarningRecordRepository;
import com.roma1453.ineawamasysforpaaus.serviceface.WarningRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class WarningRecordServiceImpl implements WarningRecordService {

    private final WarningRecordRepository warningRecordRepository;
    private final WarningDisposalRepository warningDisposalRepository;
    private final WarningEngine warningEngine;

    @Override
    public Page<WarningRecordResp> page(Long studentId, Long ruleId, Integer status, LocalDate startDate, LocalDate endDate, Integer pageNum, Integer pageSize) {
        // 实际开发中需用 Specification 拼接多个查询条件
        Page<WarningRecord> page = warningRecordRepository.findAll(PageRequest.of(pageNum - 1, pageSize));
        return page.map(this::convertToResp);
    }

    @Override
    public WarningRecordResp getById(Long id) {
        WarningRecord record = warningRecordRepository.findById(id)
                .orElseThrow(() -> new CustomException(ResultCode.WARNING_RECORD_NOT_FOUND));
        return convertToResp(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void disposal(Long id, DisposalReq req) {
        WarningRecord record = warningRecordRepository.findById(id)
                .orElseThrow(() -> new CustomException(ResultCode.WARNING_RECORD_NOT_FOUND));

        if (record.getStatus() != null && record.getStatus() == 1) {
            throw new CustomException(ResultCode.WARNING_RECORD_ALREADY_DISPOSED);
        }

        // 1. 保存处置记录
        WarningDisposal disposal = new WarningDisposal();
        disposal.setRecordId(id);
        disposal.setContent(req.getContent());
        disposal.setDisposalTime(LocalDateTime.now());
        disposal.setHandlerId(req.getHandlerId()); // 前端传或者从Token获取
        warningDisposalRepository.save(disposal);

        // 2. 更新预警状态为已处置
        record.setStatus(1);
        warningRecordRepository.save(record);
    }

    @Override
    public List<?> listDisposals(Long id) {
        return warningDisposalRepository.findByRecordId(id);
    }

    @Override
    public void runEngine() {
        log.info("手动触发预警引擎开始执行...");
        try {
            warningEngine.execute();
            log.info("预警引擎执行完成");
        } catch (Exception e) {
            log.error("预警引擎执行异常: ", e);
            throw new CustomException(ResultCode.OPERATION_FAILED, "引擎执行失败: " + e.getMessage());
        }
    }

    /**
     * Entity 转 DTO
     */
    private WarningRecordResp convertToResp(WarningRecord record) {
        WarningRecordResp resp = new WarningRecordResp();
        BeanUtils.copyProperties(record, resp);
        // TODO: 关联查询 Student 获取姓名，关联 WarningRule 获取规则名称
        return resp;
    }
}
