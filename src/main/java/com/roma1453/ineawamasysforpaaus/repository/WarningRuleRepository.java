package com.roma1453.ineawamasysforpaaus.repository;

import com.roma1453.ineawamasysforpaaus.entity.WarningRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WarningRuleRepository extends JpaRepository<WarningRule, Long> {

    /** 根据规则编码查询 */
    Optional<WarningRule> findByRuleCode(String ruleCode);

    /** 判断规则编码是否存在 */
    boolean existsByRuleCode(String ruleCode);

    /** 获取所有已启用的规则（预警引擎执行时使用） */
    List<WarningRule> findByEnabledTrue();
}
