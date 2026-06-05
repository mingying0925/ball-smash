package com.itheima.ball.config;

import com.itheima.ball.security.JwtAuthenticationFilter;
import com.itheima.ball.security.JwtUtils;
import com.itheima.ball.security.RedisBlacklistService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * 安全配置类（JWT 无状态模式）.
 * <p>迁移说明（Phase 4）:</p>
 * <ul>
 *   <li>Session 策略：{@link SessionCreationPolicy#STATELESS} — 完全无状态</li>
 *   <li>CSRF：永远禁用（Bearer Token 不受 CSRF 攻击）</li>
 *   <li>登录：通过 {@code /api/user/login} 与 {@code /api/login} 返回 JWT，不再写 HttpSession</li>
 *   <li>认证：{@link JwtAuthenticationFilter} 拦截 {@code Authorization: Bearer ...} 头</li>
 * </ul>
 *
 * <p>Dev 模式（{@code app.security.enabled=false}）仍允许所有请求通过，
 * 便于本地无 Token 调试，但 JWT 过滤器仍会注册（无 Token 时为 no-op）.</p>
 */
@Slf4j
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtUtils jwtUtils;
    private final RedisBlacklistService redisBlacklistService;

    /** 是否启用安全配置. */
    @Value("${app.security.enabled:false}")
    private boolean securityEnabled;

    /**
     * 密码加密器.
     * @return BCryptPasswordEncoder 实例
     */
    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 安全过滤链.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(final HttpSecurity http) throws Exception {
        if (securityEnabled) {
            log.info("启用生产环境安全配置 (JWT 无状态模式)");
            return configureProductionSecurity(http);
        } else {
            log.info("启用开发环境安全配置 - permitAll(JWT 过滤器仍注册但无 Token 不生效)");
            return configureDevelopmentSecurity(http);
        }
    }

    /**
     * 开发环境：禁用所有安全限制（仅过滤链层面；控制器自行校验）.
     */
    private SecurityFilterChain configureDevelopmentSecurity(final HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authorizeHttpRequests(authorize -> authorize
                .anyRequest().permitAll()
            )
            .headers(headers -> headers
                .frameOptions(frameOptions -> frameOptions.disable())
            )
            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable())
            .addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * 生产环境：JWT 鉴权 + 严格路径权限.
     */
    private SecurityFilterChain configureProductionSecurity(final HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authorizeHttpRequests(authorize -> authorize
                // 公开资源
                .requestMatchers(
                    "/", "/index", "/login", "/error",
                    "/css/**", "/js/**", "/images/**", "/favicon.ico",
                    "/webjars/**"
                ).permitAll()

                // 登录与注册 API
                .requestMatchers(
                    HttpMethod.POST, "/api/login",
                    "/api/user/login", "/api/user/register"
                ).permitAll()

                // 登出端点 - permitAll：登出时 token 可能已过期或被前端持有但服务端已拉黑，
                // 控制器会自行从 header 读 token 并写黑名单，不依赖 filter 验证
                .requestMatchers(HttpMethod.POST, "/api/logout", "/api/user/logout").permitAll()

                // 用户名校验 API
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/user/check-username", "/api/user/check-phone"
                ).permitAll()

                // 场地信息公开访问
                .requestMatchers(
                    "/api/user/courts",
                    "/api/user/courts/**",
                    "/api/user/available-dates"
                ).permitAll()

                // 穿线服务公开接口
                .requestMatchers(
                    "/api/stringing/materials",
                    "/api/stringing/calculate"
                ).permitAll()

                // 教练展示公开接口
                .requestMatchers(
                    "/api/coaches",
                    "/api/coaches/**"
                ).permitAll()

                // 战局大厅列表公开（创建/加入/退出需登录）
                .requestMatchers(HttpMethod.GET, "/api/squads", "/api/squads/{id}").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/squads/").permitAll()

                // WebSocket 端点（保持 permitAll）
                .requestMatchers("/ws/**").permitAll()

                // Swagger / OpenAPI
                .requestMatchers(
                    "/swagger-ui.html",
                    "/swagger-ui/**",
                    "/api-docs/**",
                    "/v3/api-docs/**"
                ).permitAll()

                // 健康检查
                .requestMatchers("/actuator/health", "/actuator/info").permitAll()

                // 管理员 API 需 ADMIN 角色
                .requestMatchers("/api/admin/**").hasRole("ADMIN")

                // 后台管理页面（Thymeleaf）
                .requestMatchers(
                    "/court", "/booking", "/users",
                    "/stringing-admin", "/coaches-admin"
                ).authenticated()

                // 其他请求需登录
                .anyRequest().authenticated()
            )
            .headers(headers -> headers
                .frameOptions(frameOptions -> frameOptions.sameOrigin())
            )
            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable())
            .addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * 注入 JWT 过滤器 Bean（@RequiredArgsConstructor 不会自动 new，需显式 @Bean）.
     */
    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter(jwtUtils, redisBlacklistService);
    }
}
