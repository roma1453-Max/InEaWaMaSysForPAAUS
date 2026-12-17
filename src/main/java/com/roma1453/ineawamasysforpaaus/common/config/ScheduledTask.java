package com.roma1453.ineawamasysforpaaus.common.config;

import com.roma1453.ineawamasysforpaaus.engine.WarningEngine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@EnableScheduling
public class ScheduledTask {

    private final WarningEngine warningEngine;

    /**
     * 每天凌晨 2 点执行预警扫描
     */
    @Scheduled(cron = "${sport-warning.warning.engine.cron}")
    public void runWarningEngine() {
        log.info("预警扫描任务开始执行");

        try {
            warningEngine.execute();
            log.info("预警扫描任务执行完成");
        } catch (Exception e) {
            log.error("预警扫描任务执行失败", e);
        }
    }
}
