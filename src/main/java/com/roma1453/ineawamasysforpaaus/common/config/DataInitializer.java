package com.roma1453.ineawamasysforpaaus.common.config;

import com.roma1453.ineawamasysforpaaus.entity.SysUser;
import com.roma1453.ineawamasysforpaaus.repository.SysUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 系统启动数据初始化
 * 如果数据库中没有用户，自动创建一个默认管理员账号，方便首次登录
 * 也许我应该删掉它......
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final SysUserRepository sysUserRepository;

    @Override
    public void run(String... args) {
        // 仅当用户表为空时初始化
        if (sysUserRepository.count() == 0) {
            SysUser admin = new SysUser();
            admin.setUsername("admin");
            admin.setPassword("123456"); // 明文密码
            admin.setRealName("系统管理员");
            admin.setRole("ADMIN");
            admin.setStatus(1);          // 1-正常
            admin.setPhone("13800000000");

            sysUserRepository.save(admin);
            log.info("已初始化默认管理员账号：");
            log.info("用户名: admin");
            log.info("密  码: 123456");
        }
    }
}
