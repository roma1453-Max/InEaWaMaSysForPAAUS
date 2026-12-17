package com.roma1453.ineawamasysforpaaus.common.config;

import com.roma1453.ineawamasysforpaaus.common.utils.JwtUtils;
import com.roma1453.ineawamasysforpaaus.common.utils.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Optional;

/**
 * JPA 审计配置类
 * 负责自动填充 @CreatedBy / @LastModifiedBy
 */
@Slf4j
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
@RequiredArgsConstructor
public class JpaConfig {

    private final JwtUtils jwtUtils;

    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> {
            // 1. 优先从线程上下文获取（拦截器已解析认证过）
            String contextUser = UserContext.getCurrentUser();
            if (StringUtils.hasText(contextUser)) {
                return Optional.of(contextUser);
            }

            // 2. 没有 HTTP 请求上下文 => 定时任务 / 异步线程 / 系统启动初始化
            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) {
                return Optional.of("system");
            }

            // 3. 存在 HTTP 请求，但上下文为空 => 可能是未走拦截器的公开接口/未认证请求
            HttpServletRequest request = attributes.getRequest();
            String token = jwtUtils.getTokenFromRequest(request);
            if (!StringUtils.hasText(token)) {
                log.debug("审计记录：未携带 Token 的请求 | URI: {}", request.getRequestURI());
                return Optional.of("anonymous");
            }

            // 4. 有 Token，尝试解析（正常情况拦截器已解析放入 UserContext，这里兜底）
            try {
                if (!jwtUtils.validateToken(token)) {
                    log.warn("审计记录：无效或过期的 Token | URI: {}", request.getRequestURI());
                    return Optional.of("invalid-token");
                }
                String username = jwtUtils.getUsername(token);
                if (StringUtils.hasText(username)) {
                    return Optional.of(username);
                }
                log.warn("审计记录：Token 中缺少用户名 | URI: {}", request.getRequestURI());
                return Optional.of("invalid-token");
            } catch (Exception e) {
                // 标记异常并打印堆栈
                log.error("审计记录：解析 JWT 发生程序异常 | URI: {}", request.getRequestURI(), e);
                return Optional.of("token-error");
            }
        };
    }
}
