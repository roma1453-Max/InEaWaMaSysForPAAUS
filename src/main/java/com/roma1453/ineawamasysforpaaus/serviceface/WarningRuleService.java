package com.roma1453.ineawamasysforpaaus.serviceface;

import com.roma1453.ineawamasysforpaaus.dto.req.RuleConfigReq;
import com.roma1453.ineawamasysforpaaus.entity.WarningRule;

import java.util.List;

public interface WarningRuleService {
    List<WarningRule> listAll();
    WarningRule getById(Long id);
    void create(RuleConfigReq req);
    void update(Long id, RuleConfigReq req);
    void changeStatus(Long id, Boolean enabled);
    void delete(Long id);
}
