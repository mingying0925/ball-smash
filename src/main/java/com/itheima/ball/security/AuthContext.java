package com.itheima.ball.security;

import org.springframework.security.core.Authentication;

/**
 * 认证上下文工具类.
 * <p>从 Spring Security 注入的 {@link Authentication} 提取身份信息，
 * 替代原来基于 {@code HttpSession} 的 {@code SESSION_USER_ID} / {@code SESSION_ADMIN} 读取.
 * 在 {@code app.security.enabled=false}（dev 模式）下，{@code Authentication} 为 null，
 * 提取方法返回 null，由调用方按原逻辑判定为未登录.</p>
 */
public final class AuthContext {

    private AuthContext() {
    }

    /**
     * 从 Authentication 提取普通用户 ID.
     * <p>普通用户的 JWT 主体（{@code sub} claim）就是用户 ID 的字符串形式.</p>
     *
     * @param authentication Spring Security 注入的认证对象（可能为 null）
     * @return 用户 ID；未认证或主体不是数字时返回 null
     */
    public static Long extractUserId(final Authentication authentication) {
        Object userId = extractSubjectIdAsLong(authentication);
        return userId == null ? null : (Long) userId;
    }

    /**
     * 从 Authentication 提取管理员用户名.
     * <p>管理员的 JWT 主体就是 {@code username} 字符串.</p>
     *
     * @param authentication Spring Security 注入的认证对象（可能为 null）
     * @return 用户名；未认证时返回 null
     */
    public static String extractUsername(final Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        return principal == null ? null : principal.toString();
    }

    /**
     * 判断当前是否已认证.
     */
    public static boolean isAuthenticated(final Authentication authentication) {
        return authentication != null && authentication.isAuthenticated()
                && authentication.getPrincipal() != null;
    }

    private static Object extractSubjectIdAsLong(final Authentication authentication) {
        if (!isAuthenticated(authentication)) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (!(principal instanceof String)) {
            return null;
        }
        try {
            return Long.parseLong((String) principal);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
