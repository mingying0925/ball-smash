package com.itheima.ball.config;

import com.itheima.ball.common.Constants;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCache;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.lang.NonNull;

import java.util.Arrays;
import java.util.List;

/**
 * 缓存配置类.
 * 配置应用程序的缓存策略.
 */
@Configuration
@EnableCaching
public class CacheConfig {
    
    /**
     * 开发环境缓存管理器 - 使用SimpleCacheManager.
     * @return CacheManager
     */
    @Bean
    @Profile({"dev", "development", "default"})
    @NonNull
    public CacheManager developmentCacheManager() {
        SimpleCacheManager cacheManager = new SimpleCacheManager();
        List<ConcurrentMapCache> caches = Arrays.asList(
                new ConcurrentMapCache(Constants.CACHE_COURTS),
                new ConcurrentMapCache(Constants.CACHE_USERS),
                new ConcurrentMapCache("bookings"),
                new ConcurrentMapCache("coaches"),
                new ConcurrentMapCache("stringingMaterials"),
                new ConcurrentMapCache("materials"),
                new ConcurrentMapCache("stringingConfigs")
        );
        cacheManager.setCaches(caches);
        return cacheManager;
    }
    
    /**
     * 生产环境缓存管理器.
     * 如需使用Caffeine或Redis，在此配置.
     * 
     * 使用Caffeine需要添加依赖:
     * <dependency>
     *     <groupId>com.github.ben-manes.caffeine</groupId>
     *     <artifactId>caffeine</artifactId>
     * </dependency>
     * 
     * @return CacheManager
     */
    @Bean
    @Profile({"prod", "production"})
    @NonNull
    public CacheManager productionCacheManager() {
        // 生产环境同样使用SimpleCacheManager
        // 如需更高性能，可替换为CaffeineCacheManager或RedisCacheManager
        SimpleCacheManager cacheManager = new SimpleCacheManager();
        List<ConcurrentMapCache> caches = Arrays.asList(
                new ConcurrentMapCache(Constants.CACHE_COURTS),
                new ConcurrentMapCache(Constants.CACHE_USERS),
                new ConcurrentMapCache("bookings"),
                new ConcurrentMapCache("coaches"),
                new ConcurrentMapCache("stringingMaterials"),
                new ConcurrentMapCache("materials"),
                new ConcurrentMapCache("stringingConfigs")
        );
        cacheManager.setCaches(caches);
        return cacheManager;
        
        /* Caffeine配置示例:
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();
        cacheManager.setCaffeine(Caffeine.newBuilder()
                .maximumSize(1000)
                .expireAfterWrite(Duration.ofMinutes(30))
                .recordStats());
        return cacheManager;
        */
    }
}
