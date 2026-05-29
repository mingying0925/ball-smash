package com.itheima.ball.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC配置类.
 * 开发环境: 禁用登录拦截器
 * 生产环境: 启用登录拦截器（需要取消注释下方代码）
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /**
     * 开发环境 - 禁用拦截器.
     * 不添加任何拦截器，允许所有请求直接通过.
     */
    @Override
    public void addInterceptors(@NonNull final InterceptorRegistry registry) {
        // ========== 开发环境 - 禁用拦截器 ==========
        // 不添加任何拦截器，所有请求直接通过
        
        /* ========== 生产环境 - 启用拦截器 ==========
         * 取消注释以下代码以启用登录拦截器：
         *
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                    "/login", "/api/login", "/error", "/index", "/",
                    "/h2-console/**",
                    "/css/**", "/js/**", "/images/**", "/favicon.ico",
                    "/api/user/**",
                    "/api/stringing/**"
                );
        */
    }
}