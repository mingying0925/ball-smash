package com.itheima.ball.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "squad_member", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"squad_id", "user_id"})
}, indexes = {
        @Index(name = "idx_member_squad", columnList = "squad_id"),
        @Index(name = "idx_member_user", columnList = "user_id")
})
public class SquadMember {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "squad_id", nullable = false)
    private Long squadId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "join_time", nullable = false, updatable = false)
    private LocalDateTime joinTime;

    @PrePersist
    protected void onCreate() {
        joinTime = LocalDateTime.now();
    }
}
