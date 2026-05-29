package com.itheima.ball.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 教练实体类.
 * 存储教练的展示信息，用于前端教练展示页面.
 */
@Data
@Entity
@Table(name = "coaches", indexes = {
        @Index(name = "idx_coach_status", columnList = "status"),
        @Index(name = "idx_coach_sort", columnList = "sort_order")
})
public class Coach {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /** 教练姓名. */
    @NotBlank(message = "教练姓名不能为空")
    @Size(max = 50, message = "姓名长度不能超过50个字符")
    @Column(nullable = false, length = 50)
    private String name;
    
    /** 教练等级 (1-100). */
    @Min(value = 1, message = "等级最小为1")
    @Max(value = 100, message = "等级最大为100")
    @Column(nullable = false)
    private Integer level = 80;
    
    /** 教练标语/口号. */
    @Size(max = 100, message = "标语长度不能超过100个字符")
    @Column(length = 100)
    private String tagline;
    
    /** 教练头像/照片URL. */
    @Column(length = 500)
    private String image;
    
    /** 教练简介. */
    @Column(columnDefinition = "TEXT")
    private String bio;
    
    /** 课时价格（分）. */
    @Column(name = "price", nullable = false)
    private Integer price = 30000;
    
    /** 力量属性值 (0-100). */
    @Min(0) @Max(100)
    @Column(name = "stat_strength", nullable = false)
    private Integer statStrength = 70;
    
    /** 速度属性值 (0-100). */
    @Min(0) @Max(100)
    @Column(name = "stat_speed", nullable = false)
    private Integer statSpeed = 70;
    
    /** 战术属性值 (0-100). */
    @Min(0) @Max(100)
    @Column(name = "stat_tactics", nullable = false)
    private Integer statTactics = 70;
    
    /** 经验属性值 (0-100). */
    @Min(0) @Max(100)
    @Column(name = "stat_experience", nullable = false)
    private Integer statExperience = 70;
    
    /** 耐力属性值 (0-100). */
    @Min(0) @Max(100)
    @Column(name = "stat_stamina", nullable = false)
    private Integer statStamina = 70;
    
    /** 爆发力属性值 (0-100). */
    @Min(0) @Max(100)
    @Column(name = "stat_burst", nullable = false)
    private Integer statBurst = 70;
    
    /** 专长/擅长领域. */
    @Column(length = 200)
    private String specialties;
    
    /** 联系电话（内部使用，不对外展示）. */
    @Column(length = 20)
    private String phone;
    
    /** 状态: 0-正常显示, 1-隐藏. */
    @Column(nullable = false, columnDefinition = "tinyint default 0")
    private Integer status = 0;
    
    /** 排序顺序（越小越靠前）. */
    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;
    
    /** 创建时间. */
    @Column(name = "created_at", nullable = false, updatable = false)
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
    
    /**
     * 获取属性数组（用于雷达图）.
     * 顺序：力量、速度、战术、经验、耐力、爆发
     * @return 属性数组
     */
    public int[] getStats() {
        return new int[] {
            statStrength != null ? statStrength : 0,
            statSpeed != null ? statSpeed : 0,
            statTactics != null ? statTactics : 0,
            statExperience != null ? statExperience : 0,
            statStamina != null ? statStamina : 0,
            statBurst != null ? statBurst : 0
        };
    }
    
    /**
     * 设置属性数组.
     * @param stats 属性数组 [力量, 速度, 战术, 经验, 耐力, 爆发]
     */
    public void setStats(int[] stats) {
        if (stats != null && stats.length >= 6) {
            this.statStrength = stats[0];
            this.statSpeed = stats[1];
            this.statTactics = stats[2];
            this.statExperience = stats[3];
            this.statStamina = stats[4];
            this.statBurst = stats[5];
        }
    }
    
    /**
     * 获取价格显示（元）.
     * @return 价格显示字符串
     */
    public String getPriceDisplay() {
        if (price == null) return "¥0";
        return String.format("¥%d", price / 100);
    }
    
    /**
     * 判断是否显示.
     * @return 是否显示
     */
    public boolean isVisible() {
        return status == null || status == 0;
    }
}
