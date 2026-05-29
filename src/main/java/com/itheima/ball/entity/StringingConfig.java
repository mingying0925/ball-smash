package com.itheima.ball.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 穿线服务配置实体类.
 */
@Data
@Entity
@Table(name = "stringing_config")
public class StringingConfig {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 配置键. */
    @Column(name = "config_key")
    private String configKey;

    /** 配置值. */
    @Column(name = "config_value", columnDefinition = "TEXT")
    private String configValue;

    /** 配置描述. */
    private String description;

    /** 更新时间. */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}