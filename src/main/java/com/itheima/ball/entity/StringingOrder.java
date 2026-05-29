package com.itheima.ball.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;

/**
 * 穿线订单实体类.
 */
@Data
@Entity
@Table(name = "stringing_order", indexes = {
        @Index(name = "idx_user_id", columnList = "user_id"),
        @Index(name = "idx_status", columnList = "status"),
        @Index(name = "idx_order_no", columnList = "order_no"),
        @Index(name = "idx_created_at", columnList = "created_at")
})
public class StringingOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 订单号，如XS20241201001. */
    @Column(name = "order_no", unique = true)
    private String orderNo;

    /** 用户ID. */
    @Column(name = "user_id")
    private Long userId;

    /** 关联用户实体. */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id", insertable = false, updatable = false)
    private User user;

    /** 球拍品牌. */
    @Column(name = "racket_brand")
    private String racketBrand;

    /** 球拍型号. */
    @Column(name = "racket_model")
    private String racketModel;

    /** 是否需要剪旧线. */
    @Column(name = "need_cut_old_string")
    private Boolean needCutOldString = false;

    /** 线材类型. */
    @Column(name = "string_type")
    private String stringType;

    /** 颜色. */
    private String color;

    /** 横线磅数. */
    @Column(name = "horizontal_tension")
    private Integer horizontalTension;

    /** 竖线磅数. */
    @Column(name = "vertical_tension")
    private Integer verticalTension;

    /** 服务类型：到店/邮寄. */
    @Column(name = "service_type")
    private String serviceType;

    /** 邮寄地址. */
    @Column(name = "delivery_address", columnDefinition = "TEXT")
    private String deliveryAddress;

    /** 期望完成时间. */
    @Column(name = "expected_completion_time")
    private LocalDate expectedCompletionTime;

    /** 状态：pending/processing/completed/cancelled. */
    private String status = "pending";

    /** 总价. */
    @Column(name = "total_price", precision = 10, scale = 2)
    private BigDecimal totalPrice;

    /** 管理员备注. */
    @Column(name = "admin_notes", columnDefinition = "TEXT")
    private String adminNotes;

    /** 用户备注. */
    @Column(name = "user_notes", columnDefinition = "TEXT")
    private String userNotes;

    /** 创建时间. */
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /** 更新时间. */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}