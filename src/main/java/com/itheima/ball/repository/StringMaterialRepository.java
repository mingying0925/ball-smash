package com.itheima.ball.repository;

import com.itheima.ball.entity.StringMaterial;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 线材仓库接口.
 */
public interface StringMaterialRepository extends JpaRepository<StringMaterial, Long> {
    /**
     * 根据名称查询线材.
     */
    StringMaterial findByName(String name);

    /**
     * 查询所有激活状态的线材.
     */
    List<StringMaterial> findByStatus(String status);
}