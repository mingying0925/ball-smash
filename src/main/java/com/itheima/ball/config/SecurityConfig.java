package com.itheima.ball.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * 安全配置类.
 * 根据配置文件自动切换开发/生产环境的安全策略.
 * 
 * 开发环境 (app.security.enabled=false): 禁用所有安全限制
 * 生产环境 (app.security.enabled=true): 启用完整安全配置
 */
@Slf4j
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    /** 是否启用安全配置. */
    @Value("${app.security.enabled:false}")
    private boolean securityEnabled;
    
    /** 是否启用CSRF保护. */
    @Value("${app.security.csrf-enabled:false}")
    private boolean csrfEnabled;

    /**
     * 密码加密器.
     * @return BCryptPasswordEncoder实例
     */
    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 安全过滤链配置.
     * 根据app.security.enabled配置自动选择开发或生产环境配置.
     * @param http HttpSecurity
     * @return SecurityFilterChain
     * @throws Exception 配置异常
     */
    @Bean
    public SecurityFilterChain securityFilterChain(final HttpSecurity http) throws Exception {
        if (securityEnabled) {
            log.info("启用生产环境安全配置");
            return configureProductionSecurity(http);
        } else {
            log.info("启用开发环境安全配置 - 已禁用所有安全限制");
            return configureDevelopmentSecurity(http);
        }
    }
    
    /**
     * 开发环境安全配置 - 禁用所有安全限制.
     */
    private SecurityFilterChain configureDevelopmentSecurity(final HttpSecurity http) throws Exception {
        http
            // 禁用CSRF保护
            .csrf(csrf -> csrf.disable())
            // Session管理
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
            )
            // 允许所有请求通过
            .authorizeHttpRequests(authorize -> authorize
                .anyRequest().permitAll()
            )
            // 允许iframe嵌入
            .headers(headers -> headers
                .frameOptions(frameOptions -> frameOptions.disable())
            )
            // 禁用表单登录和HTTP Basic认证
            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable());

        return http.build();
    }
    
    /**
     * 生产环境安全配置 - 启用完整安全限制.
     */
    private SecurityFilterChain configureProductionSecurity(final HttpSecurity http) throws Exception {
        // CSRF配置
        if (csrfEnabled) {
            http.csrf(csrf -> csrf
                .ignoringRequestMatchers(
                    "/api/login", 
                    "/api/user/login", 
                    "/api/user/register",
                    "/api/stringing/**"
                )
            );
        } else {
            http.csrf(csrf -> csrf.disable());
        }
        
        http
            // Session管理
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                .maximumSessions(3)
                .maxSessionsPreventsLogin(false)
            )
            // 访问控制配置
            .authorizeHttpRequests(authorize -> authorize
                // 公开资源 - 不需要认证
                .requestMatchers(
                    "/", "/index", "/login", "/error",
                    "/css/**", "/js/**", "/images/**", "/favicon.ico",
                    "/webjars/**"
                ).permitAll()
                
                // 管理员登录API
                .requestMatchers("/api/login").permitAll()
                
                // 用户端公开API
                .requestMatchers(
                    "/api/user/register", 
                    "/api/user/login",
                    "/api/user/check-username", 
                    "/api/user/check-phone"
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
                
                // 教练展示公开接口 - 所有用户可访问
                .requestMatchers(
                    "/api/coaches", 
                    "/api/coaches/**"
                ).permitAll()
                
                // 战局大厅公开接口 - 列表查看无需登录
                .requestMatchers(
                    "/api/squads",
                    "/api/squads/"
                ).permitAll()
                
                // WebSocket端点
                .requestMatchers("/ws/**").permitAll()
                
                // Swagger/OpenAPI文档
                .requestMatchers(
                    "/swagger-ui.html", 
                    "/swagger-ui/**", 
                    "/api-docs/**",
                    "/v3/api-docs/**"
                ).permitAll()
                
                // 用户个人API - 需要认证
                .requestMatchers(
                    "/api/user/info", 
                    "/api/user/bookings", 
                    "/api/user/bookings/**",
                    "/api/user/password", 
                    "/api/user/update-info"
                ).authenticated()
                
                // 穿线订单API - 需要认证
                .requestMatchers(
                    "/api/stringing/orders/my", 
                    "/api/stringing/orders/**"
                ).authenticated()
                
                // 管理员API - 需要ADMIN角色
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                
                // 后台管理页面 - 需要认证
                .requestMatchers(
                    "/court", "/booking", "/users", "/stringing-admin", "/coaches-admin"
                ).authenticated()
                
                // 其他请求需要认证
                .anyRequest().authenticated()
            )
            // 允许同源iframe嵌入
            .headers(headers -> headers
                .frameOptions(frameOptions -> frameOptions.sameOrigin())
            )
            // 禁用Spring Security默认的表单登录和HTTP Basic
            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable());

        return http.build();
    }
}