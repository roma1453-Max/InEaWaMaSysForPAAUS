package com.roma1453.ineawamasysforpaaus.engine.factory;

import com.roma1453.ineawamasysforpaaus.engine.strategy.IndicatorStrategy;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 策略工厂
 * 根据规则代码 (ruleCode) 返回对应的计算策略
 */
@Component
public class StrategyFactory {

    // 将 Spring 注入的所有策略实现类，以 ruleCode 为 Key 存入 Map 中
    private final Map<String, IndicatorStrategy> strategyMap = new ConcurrentHashMap<>();

    /**
     * 利用构造器注入，Spring 会自动将所有策略类作为 List 传进来
     */
    public StrategyFactory(List<IndicatorStrategy> strategies) {
        for (IndicatorStrategy strategy : strategies) {
            strategyMap.put(strategy.getRuleCode(), strategy);
        }
    }

    /**
     * 获取策略
     * @param ruleCode 规则编码
     * @return 对应的策略实现
     */
    public IndicatorStrategy getStrategy(String ruleCode) {
        return strategyMap.get(ruleCode);
    }
}
