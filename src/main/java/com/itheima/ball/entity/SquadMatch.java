package com.itheima.ball.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "squad_match", indexes = {
        @Index(name = "idx_squad_status", columnList = "status"),
        @Index(name = "idx_squad_creator", columnList = "creator_id")
})
public class SquadMatch {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "战局标题不能为空")
    @Column(name = "title", nullable = false, length = 100)
    private String title;

    @NotNull(message = "等级要求不能为空")
    @Column(name = "level", nullable = false, columnDefinition = "tinyint default 1")
    private Integer level = 1;

    @NotBlank(message = "比赛时间不能为空")
    @Column(name = "match_time", nullable = false, length = 100)
    private String matchTime;

    @Column(name = "match_start_time")
    private LocalDateTime matchStartTime;

    @NotBlank(message = "场地信息不能为空")
    @Column(name = "court_info", nullable = false, length = 100)
    private String courtInfo;

    @Column(name = "cost_rule", length = 100)
    private String costRule;

    @NotNull(message = "总坑位数不能为空")
    @Column(name = "total_slots", nullable = false, columnDefinition = "tinyint default 4")
    private Integer totalSlots = 4;

    @NotNull(message = "已加入人数不能为空")
    @Column(name = "joined_slots", nullable = false, columnDefinition = "tinyint default 0")
    private Integer joinedSlots = 0;

    @Column(name = "status", nullable = false, columnDefinition = "tinyint default 0")
    private Integer status = 0;

    @Column(name = "creator_id")
    private Long creatorId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = 0;
        }
        if (joinedSlots == null) {
            joinedSlots = 0;
        }
        if (totalSlots == null) {
            totalSlots = 4;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
