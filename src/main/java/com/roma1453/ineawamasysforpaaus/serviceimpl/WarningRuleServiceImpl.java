package com.roma1453.ineawamasysforpaaus.serviceimpl;

import com.roma1453.ineawamasysforpaaus.common.exception.CustomException;
import com.roma1453.ineawamasysforpaaus.common.result.ResultCode;
import com.roma1453.ineawamasysforpaaus.dto.req.RuleConfigReq;
import com.roma1453.ineawamasysforpaaus.entity.WarningRule;
import com.roma1453.ineawamasysforpaaus.repository.WarningRuleRepository;
import com.roma1453.ineawamasysforpaaus.serviceface.WarningRuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WarningRuleServiceImpl implements WarningRuleService {

    private final WarningRuleRepository warningRuleRepository;

    @Override
    public List<WarningRule> listAll() {
        return warningRuleRepository.findAll();
    }

    @Override
    public WarningRule getById(Long id) {
        return warningRuleRepository.findById(id)
                .orElseThrow(() -> new CustomException(ResultCode.WARNING_RULE_NOT_FOUND));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(RuleConfigReq req) {
        if (warningRuleRepository.existsByRuleCode(req.getRuleCode())) {
            throw new CustomException(ResultCode.WARNING_RULE_CODE_DUPLICATE);
        }
        WarningRule rule = new WarningRule();
        BeanUtils.copyProperties(req, rule);
        rule.setEnabled(true); // 默认启用
        warningRuleRepository.save(rule);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, RuleConfigReq req) {
        WarningRule rule = getById(id);

        if (!rule.getRuleCode().equals(req.getRuleCode())
                && warningRuleRepository.existsByRuleCode(req.getRuleCode())) {
            throw new CustomException(ResultCode.WARNING_RULE_CODE_DUPLICATE);
        }

        BeanUtils.copyProperties(req, rule);
        rule.setId(id);
        warningRuleRepository.save(rule);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(Long id, Boolean enabled) {
        WarningRule rule = getById(id);
        rule.setEnabled(enabled);
        warningRuleRepository.save(rule);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        warningRuleRepository.deleteById(id);
    }
}
