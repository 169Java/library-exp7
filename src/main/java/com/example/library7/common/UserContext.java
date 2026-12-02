package com.example.library7.common;

/**
 * 当前请求的登录用户上下文：由 JWT 拦截器写入，请求结束时清理，避免线程复用造成串号。
 *
 * @author 169Java
 * @date 2026-12-02
 */
public final class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
