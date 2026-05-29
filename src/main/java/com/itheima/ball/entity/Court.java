package com.itheima.ball.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Entity
@Table(name = "`court`")
public class Court {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "场地名称不能为空")
    @Column(nullable = false)
    private String name;

    @Column(name = "`status`", nullable = false, columnDefinition = "tinyint default 0")
    private Integer status; // 0-可用，1-维护中
}