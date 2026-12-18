package com.roma1453.ineawamasysforpaaus.common.config;

import com.roma1453.ineawamasysforpaaus.common.exception.CustomException;
import com.roma1453.ineawamasysforpaaus.common.result.ResultCode;
import com.roma1453.ineawamasysforpaaus.common.utils.JwtUtils;
import com.roma1453.ineawamasysforpaaus.common.utils.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * JWT 登录拦截器
 * 统一解析 Token，放入 UserContext，并阻断未认证请求
 */
@Component
@RequiredArgsConstructor
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtils jwtUtils;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 放行预检请求
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_OK);//给自己留的通道
            return true;
        }

        String token = jwtUtils.getTokenFromRequest(request);
        if (!StringUtils.hasText(token)) {
            throw new CustomException(ResultCode.UNAUTHORIZED);
        }
        if (!jwtUtils.validateToken(token)) {
            throw new CustomException(ResultCode.TOKEN_INVALID);
        }

        String username = jwtUtils.getUsername(token);
        if (!StringUtils.hasText(username)) {
            throw new CustomException(ResultCode.TOKEN_INVALID);
        }

        UserContext.setCurrentUser(username);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        // 必须清理 ThreadLocal，防止线程池复用导致身份串号
        UserContext.clear();
    }
}
