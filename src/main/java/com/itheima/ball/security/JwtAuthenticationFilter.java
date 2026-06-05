package com.itheima.ball.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * JWT 认证过滤器.
 * <p>继承 {@link OncePerRequestFilter}，每个请求只执行一次.
 * 流程：</p>
 * <ol>
 *   <li>从 {@code Authorization: Bearer xxxx} 头提取 Token</li>
 *   <li>调用 {@link JwtUtils#parseClaims(String)} 解析</li>
 *   <li>解析成功 → 构建 {@link UsernamePasswordAuthenticationToken} 并写入 SecurityContext</li>
 *   <li>解析失败（缺失/过期/伪造）→ 放行但不设 context，由后续 Security 链按 {@code .authenticated()} 规则返 401</li>
 * </ol>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    /** Authorization 头前缀. */
    private static final String AUTH_HEADER = "Authorization";

    /** Bearer 前缀. */
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtUtils jwtUtils;
    private final RedisBlacklistService redisBlacklistService;

    @Override
    protected void doFilterInternal(
            @NonNull final HttpServletRequest request,
            @NonNull final HttpServletResponse response,
            @NonNull final FilterChain filterChain) throws ServletException, IOException {

        String token = extractToken(request);
        if (token != null) {
            authenticateFromToken(token, request);
        }

        filterChain.doFilter(request, response);
    }

    /**
     * 从请求头提取 Token.
     */
    private String extractToken(final HttpServletRequest request) {
        String header = request.getHeader(AUTH_HEADER);
        if (header == null || !header.startsWith(BEARER_PREFIX)) {
            return null;
        }
        return header.substring(BEARER_PREFIX.length()).trim();
    }

    /**
     * 解析 Token 并构建 Authentication.
     */
    private void authenticateFromToken(final String token, final HttpServletRequest request) {
        // 先查黑名单：命中则拒绝（即便 token 未过期，SecurityContext 保持空，由 .authenticated() 返 401）
        if (redisBlacklistService.isBlacklisted(token)) {
            log.info("Token 在黑名单中, 拒绝访问");
            return;
        }

        Claims claims = jwtUtils.parseClaims(token);
        if (claims == null) {
            // 解析失败（过期/伪造/签名错）— 不设 context，由后续 .authenticated() 拦截
            return;
        }

        String subject = claims.getSubject();
        String role = claims.get("role", String.class);
        String type = claims.get("type", String.class);

        if (subject == null || role == null) {
            log.warn("JWT 缺少 subject 或 role 字段，跳过认证");
            return;
        }

        // 角色 -> Spring Security 权限
        String authority = "ROLE_" + role;
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                subject,
                null,
                List.of(new SimpleGrantedAuthority(authority))
        );
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

        // 携带扩展信息（type）便于 Controller 区分用户/管理员
        if (type != null) {
            authentication.setDetails(new JwtAuthDetails(subject, role, type));
        }

        SecurityContextHolder.getContext().setAuthentication(authentication);
        log.debug("JWT 认证成功: subject={}, role={}, type={}", subject, role, type);
    }

    /**
     * JWT 认证详情载体，便于 Controller 通过 Authentication.getDetails() 获取完整身份.
     */
    public record JwtAuthDetails(String subject, String role, String type) {
    }
}
