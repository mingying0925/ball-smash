package com.itheima.ball.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 工具类.
 * <p>提供 Token 生成、解析、字段提取与过期校验能力.
 * 密钥从 {@code app.jwt.secret} 配置项注入，长度必须 ≥ 32 字节（HS256 强制要求）.</p>
 *
 * <h3>Token 载荷（Claims）结构</h3>
 * <ul>
 *   <li>{@code sub}: 主体标识（普通用户为 userId 字符串；管理员为 username）</li>
 *   <li>{@code role}: {@code USER} | {@code ADMIN}</li>
 *   <li>{@code type}: {@code user} | {@code admin}</li>
 *   <li>{@code iat} / {@code exp}: 标准时间戳</li>
 * </ul>
 */
@Slf4j
@Component
public class JwtUtils {

    /** 普通用户角色标识. */
    public static final String ROLE_USER = "USER";

    /** 管理员角色标识. */
    public static final String ROLE_ADMIN = "ADMIN";

    /** 主体类型：普通用户. */
    public static final String TYPE_USER = "user";

    /** 主体类型：管理员. */
    public static final String TYPE_ADMIN = "admin";

    /** JWT 密钥（≥ 32 字节）从配置项注入. */
    @Value("${app.jwt.secret:}")
    private String secret;

    /** Token 过期时间（毫秒），默认 24 小时. */
    @Value("${app.jwt.expiration:86400000}")
    private long expirationMs;

    /** 编译后的密钥实例. */
    private SecretKey signingKey;

    @PostConstruct
    void init() {
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException(
                    "app.jwt.secret 未配置，JWT 鉴权无法启动。请在 application*.properties 中设置或通过环境变量 APP_JWT_SECRET 注入。");
        }
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            throw new IllegalStateException(
                    "app.jwt.secret 长度不足 32 字节（HS256 最低要求），当前长度: " + keyBytes.length);
        }
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        log.info("JwtUtils 初始化完成，密钥长度={} bytes，过期时间={} ms", keyBytes.length, expirationMs);
    }

    /**
     * 生成 JWT Token.
     *
     * @param subjectId 主体标识（用户 ID 字符串 / 管理员用户名）
     * @param role      {@link #ROLE_USER} 或 {@link #ROLE_ADMIN}
     * @param type      {@link #TYPE_USER} 或 {@link #TYPE_ADMIN}
     * @return 编码后的 JWT 字符串
     */
    public String generateToken(final String subjectId, final String role, final String type) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);
        return Jwts.builder()
                .subject(subjectId)
                .claim("role", role)
                .claim("type", type)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    /**
     * 解析 Token，返回 Claims；解析失败或过期时返回 null.
     *
     * @param token JWT 字符串
     * @return Claims 解析结果；无效或过期返回 null
     */
    public Claims parseClaims(final String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        try {
            Jws<Claims> jws = Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token);
            return jws.getPayload();
        } catch (ExpiredJwtException e) {
            log.warn("JWT 已过期: subject={}", e.getClaims() != null ? e.getClaims().getSubject() : "unknown");
            return null;
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("JWT 解析失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 提取 subject（用户 ID 字符串 / 管理员用户名）.
     */
    public String extractSubject(final String token) {
        Claims claims = parseClaims(token);
        return claims == null ? null : claims.getSubject();
    }

    /**
     * 提取 role 字段.
     */
    public String extractRole(final String token) {
        Claims claims = parseClaims(token);
        return claims == null ? null : claims.get("role", String.class);
    }

    /**
     * 提取 type 字段（user / admin）.
     */
    public String extractType(final String token) {
        Claims claims = parseClaims(token);
        return claims == null ? null : claims.get("type", String.class);
    }

    /**
     * 判断 Token 是否已过期.
     */
    public boolean isExpired(final String token) {
        Claims claims = parseClaims(token);
        return claims == null || claims.getExpiration().before(new Date());
    }

    /**
     * 从 HTTP 请求头提取裸 Token（去除 "Bearer " 前缀）.
     * <p>消除控制器与过滤器之间的重复 header 解析逻辑.</p>
     *
     * @param request HTTP 请求
     * @return 裸 token 字符串；无 header / 格式错 / 空 token 时返回 null
     */
    public String extractTokenFromRequest(final HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            return null;
        }
        String token = header.substring("Bearer ".length()).trim();
        return token.isEmpty() ? null : token;
    }

    /**
     * 计算 Token 距自然过期的剩余毫秒数.
     * <p>用于登出时设置 Redis 黑名单 TTL：让黑名单条目与 token 同生命周期，
     * 避免长期堆积占内存.</p>
     *
     * @param token JWT 字符串
     * @return 剩余毫秒数（≥ 0）；token 无效 / 已过期 / 解析失败时返回 0
     */
    public long getRemainingTimeMillis(final String token) {
        Claims claims = parseClaims(token);
        if (claims == null || claims.getExpiration() == null) {
            return 0L;
        }
        long remaining = claims.getExpiration().getTime() - System.currentTimeMillis();
        return Math.max(0L, remaining);
    }
}
