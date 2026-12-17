package com.roma1453.ineawamasysforpaaus.common.utils;

/**
 * 当前登录用户上下文（基于 ThreadLocal）
 * 拦截器解析 JWT 后存入，请求结束时清除
 */
public class UserContext {

    private static final ThreadLocal<String> CURRENT_USER = new ThreadLocal<>();

    public static void setCurrentUser(String username) {
        CURRENT_USER.set(username);
    }

    public static String getCurrentUser() {
        return CURRENT_USER.get();
    }

    public static void clear() {
        CURRENT_USER.remove();
    }
}
