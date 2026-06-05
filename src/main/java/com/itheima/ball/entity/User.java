package com.itheima.ball.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体类.
 */
@Data
@Entity
@Table(name = "users", indexes = {
        @Index(name = "idx_username", columnList = "username"),
        @Index(name = "idx_phone", columnList = "phone"),
        @Index(name = "idx_member_level", columnList = "member_level")
})
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "用户名不能为空")
    @Column(unique = true, nullable = false, length = 50)
    private String username;

    @NotBlank(message = "密码不能为空")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(nullable = false)
    private String password;

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    @Column(unique = true, nullable = false, length = 11)
    private String phone;

    @Email(message = "邮箱格式不正确")
    @Column(length = 100)
    private String email;

    /** 性别: 0-未知, 1-男, 2-女. */
    @Column(columnDefinition = "tinyint default 0")
    private Integer gender = 0;

    /** 会员等级: 0-普通用户, 1-会员用户. */
    @Column(name = "member_level", columnDefinition = "tinyint default 0")
    private Integer memberLevel = 0;

    /** 会员状态: 0-非会员, 1-正常, 2-已过期. */
    @Column(name = "member_status", columnDefinition = "tinyint default 0")
    private Integer memberStatus = 0;

    /** 会员有效期开始时间. */
    @Column(name = "member_start_time")
    private LocalDateTime memberStartTime;

    /** 会员有效期结束时间. */
    @Column(name = "member_end_time")
    private LocalDateTime memberEndTime;

    /** 会员折扣率: 例如80表示8折. */
    @Column(name = "member_discount", columnDefinition = "tinyint default 100")
    private Integer memberDiscount = 100;

    /** 累计预约次数. */
    @Column(name = "booking_count", columnDefinition = "int default 0")
    private Integer bookingCount = 0;

    /** 账号状态: 0-正常, 1-禁用. */
    @Column(columnDefinition = "tinyint default 0")
    private Integer status = 0;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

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
