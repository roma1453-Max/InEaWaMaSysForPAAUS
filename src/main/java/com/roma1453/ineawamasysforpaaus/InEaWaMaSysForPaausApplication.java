package com.roma1453.ineawamasysforpaaus;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling           // 启用定时任务（预警引擎扫描）
public class InEaWaMaSysForPaausApplication {

    public static void main(String[] args) {

        SpringApplication.run(InEaWaMaSysForPaausApplication.class, args);
    }

}
