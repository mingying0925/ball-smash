package com.itheima.ball.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Set;

/**
 * 运维开发接口守卫.
 * <p>
 * 用于保护 dev/test 环境下的高危运维接口（例如一键清库），提供双重验证：
 * <ol>
 *   <li>Profile 门：仅允许非 prod 环境调用</li>
 *   <li>Token 头：必须携带 {@code X-Dev-Ops-Token} 请求头，值与配置项 {@code app.dev.ops-token} 一致</li>
 * </ol>
 * 失败统一抛出 {@link AccessDeniedException}，由 GlobalExceptionHandler 转为 403 业务响应.
 */
@Slf4j
@Service
public class DevOpsGuardService {

    /** 允许调用 dev 运维接口的 profile 白名单（大小写不敏感） . */
    private static final Set<String> ALLOWED_PROFILES = Set.of(
            "dev", "development", "test", "default"
    );

    /**
     * 配置项注入：dev 运维 Token.
     * <p>严禁代码中硬编码默认值；留空则 dev 接口完全不可用（推荐 prod 行为）.</p>
     */
    @Value("${app.dev.ops-token:}")
    private String expectedToken;

    /** 当前激活的 profile. */
    @Value("${spring.profiles.active:default}")
    private String activeProfile;

    /**
     * 综合判断：profile 门 + Token 头双重验证.
     *
     * @param tokenFromHeader 请求头 {@code X-Dev-Ops-Token} 的值（可为 null）
     * @throws AccessDeniedException 任一验证失败时抛出
     */
    public void checkDevOpsAccess(final String tokenFromHeader) {
        checkProfileAllowed();
        checkTokenValid(tokenFromHeader);
        log.info("dev 运维接口调用通过: profile={}", activeProfile);
    }

    /**
     * 判断当前 profile 是否允许 dev 运维操作.
     */
    private void checkProfileAllowed() {
        if (activeProfile == null) {
            log.error("拒绝 dev 接口调用：当前 profile 为空");
            throw new AccessDeniedException("权限不足，无法访问该资源");
        }
        if (!ALLOWED_PROFILES.contains(activeProfile.toLowerCase())) {
            log.error("拒绝 dev 接口调用：当前 profile={} 不在白名单内", activeProfile);
            throw new AccessDeniedException("权限不足，无法访问该资源");
        }
    }

    /**
     * 验证 Token 头是否与配置项匹配.
     * <p>使用 {@link MessageDigest#isEqual(byte[], byte[])} 进行常量时间比较，防止时序攻击.</p>
     * <p>不区分"缺失"与"错误"，统一提示，防信息泄露.</p>
     */
    private void checkTokenValid(final String tokenFromHeader) {
        if (expectedToken == null || expectedToken.isEmpty()) {
            log.error("拒绝 dev 接口调用：app.dev.ops-token 未配置（生产环境必须留空）");
            throw new AccessDeniedException("权限不足，无法访问该资源");
        }
        if (tokenFromHeader == null) {
            log.warn("dev 接口调用失败：请求未携带 X-Dev-Ops-Token 头");
            throw new AccessDeniedException("权限不足，无法访问该资源");
        }

        byte[] expectedBytes = expectedToken.getBytes(StandardCharsets.UTF_8);
        byte[] providedBytes = tokenFromHeader.getBytes(StandardCharsets.UTF_8);
        if (!MessageDigest.isEqual(expectedBytes, providedBytes)) {
            log.warn("dev 接口 Token 验证失败");
            throw new AccessDeniedException("权限不足，无法访问该资源");
        }
    }
}
