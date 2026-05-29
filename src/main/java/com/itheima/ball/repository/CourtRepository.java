package com.itheima.ball.repository;

import com.itheima.ball.entity.Court;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 场地数据访问接口.
 */
@Repository
public interface CourtRepository extends JpaRepository<Court, Long> {
    
    /**
     * 根据状态查询场地列表.
     * @param status 场地状态
     * @return 场地列表
     */
    List<Court> findByStatus(Integer status);
    
    /**
     * 根据名称查询场地.
     * @param name 场地名称
     * @return 场地列表
     */
    List<Court> findByNameContaining(String name);
    
    /**
     * 检查场地名称是否存在.
     * @param name 场地名称
     * @return 是否存在
     */
    boolean existsByName(String name);
}