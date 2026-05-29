package com.itheima.ball.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 会员升级记录实体类.
 */
@Data
@Entity
@Table(name = "member_upgrade_record")
public class MemberUpgradeRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 用户ID. */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /** 旧会员等级. */
    @Column(name = "old_member_level", nullable = false)
    private Integer oldMemberLevel;

    /** 新会员等级. */
    @Column(name = "new_member_level", nullable = false)
    private Integer newMemberLevel;

    /** 旧会员状态. */
    @Column(name = "old_member_status", nullable = false)
    private Integer oldMemberStatus;

    /** 新会员状态. */
    @Column(name = "new_member_status", nullable = false)
    private Integer newMemberStatus;

    /** 旧折扣率. */
    @Column(name = "old_discount", nullable = false)
    private Integer oldDiscount;

    /** 新折扣率. */
    @Column(name = "new_discount", nullable = false)
    private Integer newDiscount;

    /** 操作人ID（管理员ID）. */
    @Column(name = "operator_id", nullable = false)
    private Long operatorId;

    /** 操作人姓名. */
    @Column(name = "operator_name", nullable = false, length = 50)
    private String operatorName;

    /** 升级原因. */
    @Column(length = 255)
    private String reason;

    /** 记录创建时间. */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}