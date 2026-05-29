package com.itheima.ball.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 线材实体类.
 */
@Data
@Entity
@Table(name = "string_material")
public class StringMaterial {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 线材名称，如YONEX BG65. */
    private String name;

    /** 线材描述. */
    private String description;

    /** 价格. */
    private BigDecimal price;

    /** 库存数量. */
    private Integer stock = 0;

    /** 状态：active/inactive. */
    private String status = "active";

    /** 创建时间. */
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}