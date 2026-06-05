package com.itheima.ball.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * JWT Token 黑名单服务（基于 Redis）.
 * <p>登出时将 token 写入黑名单，过期时间与 token TTL 对齐，
 * 保证 token 自然过期后黑名单条目自动清理，避免内存泄漏.</p>
 *
 * <h3>降级策略</h3>
 * <p>Redis 不可用时，{@link #addToBlacklist} 返回 false（不阻塞登出流程），
 * {@link #isBlacklisted} 返回 false（不阻塞业务请求）.
 * 代价：Redis 宕机窗口内，已登出 token 仍可使用至自然过期. 日志会有 ERROR/WARN.</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RedisBlacklistService {

    /** Redis Key 前缀. */
    public static final String KEY_PREFIX = "jwt_blacklist:";

    private final StringRedisTemplate stringRedisTemplate;

    /**
     * 将 token 加入黑名单，过期时间 = remainingTimeMillis.
     *
     * @param token               原始 JWT 字符串
     * @param remainingTimeMillis 剩余毫秒数（≤ 0 时不写入）
     * @return 成功 true；Redis 异常或参数非法时降级返 false
     */
    public boolean addToBlacklist(final String token, final long remainingTimeMillis) {
        if (token == null || token.isBlank() || remainingTimeMillis <= 0) {
            return false;
        }
        try {
            stringRedisTemplate.opsForValue()
                    .set(KEY_PREFIX + token, "1", remainingTimeMillis, TimeUnit.MILLISECONDS);
            log.info("Token 已加入黑名单, ttl={} ms", remainingTimeMillis);
            return true;
        } catch (Exception e) {
            log.error("Redis 写入黑名单失败（降级放行登出流程）: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 检查 token 是否在黑名单中.
     *
     * @param token 原始 JWT 字符串
     * @return 命中 true；Redis 异常时降级返 false（不阻塞业务）
     */
    public boolean isBlacklisted(final String token) {
        if (token == null || token.isBlank()) {
            return false;
        }
        try {
            Boolean exists = stringRedisTemplate.hasKey(KEY_PREFIX + token);
            return Boolean.TRUE.equals(exists);
        } catch (Exception e) {
            log.warn("Redis 黑名单查询失败（降级放行业务）: {}", e.getMessage());
            return false;
        }
    }
}
