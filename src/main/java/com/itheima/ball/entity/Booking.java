package com.itheima.ball.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 预约实体类.
 */
@Data
@Entity
@Table(name = "booking", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"court_id", "date", "time_slot"})
}, indexes = {
        @Index(name = "idx_user_id", columnList = "user_id"),
        @Index(name = "idx_booking_date", columnList = "date"),
        @Index(name = "idx_court_date", columnList = "court_id,date"),
        @Index(name = "idx_booking_status", columnList = "booking_status")
})
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 用户ID，可为空（兼容管理员后台添加的预约）. */
    @Column(name = "user_id")
    private Long userId;

    @NotNull(message = "场地ID不能为空")
    @Column(name = "court_id", nullable = false)
    private Long courtId;

    @NotNull(message = "预约日期不能为空")
    @Column(name = "date", nullable = false)
    private LocalDate date;

    @NotBlank(message = "时间段不能为空")
    @Column(name = "time_slot", nullable = false)
    private String timeSlot;

    @NotBlank(message = "预约人姓名不能为空")
    @Column(name = "booker_name", nullable = false)
    private String bookerName;

    @NotBlank(message = "预约人电话不能为空")
    @Column(nullable = false)
    private String phone;

    /** 预约状态: 0-正常, 1-已取消, 2-已完成. */
    @Column(name = "booking_status", nullable = false, columnDefinition = "tinyint default 0")
    private Integer status = 0;

    /** 原价（分）. */
    @Column(name = "original_price", nullable = false, columnDefinition = "int default 0")
    private Integer originalPrice = 0;

    /** 折扣率: 例如80表示8折. */
    @Column(name = "discount_rate", nullable = false, columnDefinition = "tinyint default 100")
    private Integer discountRate = 100;

    /** 最终价格（分）. */
    @Column(name = "final_price", nullable = false, columnDefinition = "int default 0")
    private Integer finalPrice = 0;

    /** 支付状态: 0-未支付, 1-已支付. */
    @Column(name = "payment_status", nullable = false, columnDefinition = "tinyint default 0")
    private Integer paymentStatus = 0;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    /** 乐观锁版本号. */
    @Version
    @Column(name = "version", nullable = false)
    private Long version = 0L;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) {
            status = 0;
        }
    }
}