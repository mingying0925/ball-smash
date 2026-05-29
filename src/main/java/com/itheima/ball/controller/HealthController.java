package com.itheima.ball.controller;

import com.itheima.ball.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.info.BuildProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 健康检查控制器.
 * 提供系统健康状态检查接口.
 */
@Slf4j
@RestController
@RequestMapping("/api/health")
@RequiredArgsConstructor
public class HealthController {
    
    private final DataSource dataSource;
    private final Optional<BuildProperties> buildProperties;
    
    @Value("${spring.profiles.active:dev}")
    private String activeProfile;
    
    @Value("${spring.application.name:ball}")
    private String applicationName;
    
    /**
     * 健康检查接口.
     * @return 健康状态信息
     */
    @GetMapping
    public ApiResponse<Map<String, Object>> health() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", LocalDateTime.now());
        health.put("application", applicationName);
        health.put("profile", activeProfile);
        
        // 检查数据库连接
        health.put("database", checkDatabase());
        
        // 版本信息
        buildProperties.ifPresent(props -> {
            Map<String, String> buildInfo = new HashMap<>();
            buildInfo.put("version", props.getVersion());
            buildInfo.put("name", props.getName());
            buildInfo.put("time", props.getTime() != null ? props.getTime().toString() : "unknown");
            health.put("build", buildInfo);
        });
        
        return ApiResponse.success(health, "系统运行正常");
    }
    
    /**
     * 简单健康检查（用于负载均衡器）.
     * @return 简单状态
     */
    @GetMapping("/ping")
    public ApiResponse<String> ping() {
        return ApiResponse.success("pong");
    }
    
    /**
     * 就绪检查接口.
     * @return 就绪状态
     */
    @GetMapping("/ready")
    public ApiResponse<Map<String, Object>> ready() {
        Map<String, Object> readiness = new HashMap<>();
        
        boolean dbReady = checkDatabaseConnection();
        readiness.put("database", dbReady ? "READY" : "NOT_READY");
        
        boolean allReady = dbReady;
        readiness.put("status", allReady ? "READY" : "NOT_READY");
        readiness.put("timestamp", LocalDateTime.now());
        
        if (allReady) {
            return ApiResponse.success(readiness, "系统已就绪");
        } else {
            return ApiResponse.fail(503, "系统未就绪");
        }
    }
    
    /**
     * 存活检查接口.
     * @return 存活状态
     */
    @GetMapping("/live")
    public ApiResponse<Map<String, Object>> live() {
        Map<String, Object> liveness = new HashMap<>();
        liveness.put("status", "ALIVE");
        liveness.put("timestamp", LocalDateTime.now());
        
        // 添加JVM信息
        Runtime runtime = Runtime.getRuntime();
        Map<String, Object> jvm = new HashMap<>();
        jvm.put("totalMemory", formatBytes(runtime.totalMemory()));
        jvm.put("freeMemory", formatBytes(runtime.freeMemory()));
        jvm.put("usedMemory", formatBytes(runtime.totalMemory() - runtime.freeMemory()));
        jvm.put("maxMemory", formatBytes(runtime.maxMemory()));
        jvm.put("processors", runtime.availableProcessors());
        liveness.put("jvm", jvm);
        
        return ApiResponse.success(liveness, "系统存活");
    }
    
    /**
     * 检查数据库状态.
     * @return 数据库状态信息
     */
    private Map<String, Object> checkDatabase() {
        Map<String, Object> dbStatus = new HashMap<>();
        long startTime = System.currentTimeMillis();
        
        try (Connection conn = dataSource.getConnection()) {
            boolean valid = conn.isValid(5);
            long responseTime = System.currentTimeMillis() - startTime;
            
            dbStatus.put("status", valid ? "UP" : "DOWN");
            dbStatus.put("responseTime", responseTime + "ms");
            dbStatus.put("database", conn.getMetaData().getDatabaseProductName());
            dbStatus.put("version", conn.getMetaData().getDatabaseProductVersion());
        } catch (Exception e) {
            log.error("数据库健康检查失败", e);
            dbStatus.put("status", "DOWN");
            dbStatus.put("error", e.getMessage());
        }
        
        return dbStatus;
    }
    
    /**
     * 检查数据库连接是否可用.
     * @return 是否可用
     */
    private boolean checkDatabaseConnection() {
        try (Connection conn = dataSource.getConnection()) {
            return conn.isValid(5);
        } catch (Exception e) {
            log.error("数据库连接检查失败", e);
            return false;
        }
    }
    
    /**
     * 格式化字节数.
     * @param bytes 字节数
     * @return 格式化后的字符串
     */
    private String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        String pre = "KMGTPE".charAt(exp - 1) + "";
        return String.format("%.2f %sB", bytes / Math.pow(1024, exp), pre);
    }
}
