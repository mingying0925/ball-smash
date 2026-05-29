package com.itheima.ball.repository;

import com.itheima.ball.entity.StringingOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * 穿线订单仓库接口.
 */
public interface StringingOrderRepository extends JpaRepository<StringingOrder, Long> {
    /**
     * 根据用户ID查询穿线订单.
     */
    List<StringingOrder> findByUserId(Long userId);

    /**
     * 根据状态查询穿线订单.
     */
    Page<StringingOrder> findByStatus(String status, Pageable pageable);

    /**
     * 根据用户ID和状态查询穿线订单.
     */
    List<StringingOrder> findByUserIdAndStatus(Long userId, String status);

    /**
     * 获取所有穿线订单并关联查询用户信息（分页）
     */
    @Query("SELECT o FROM StringingOrder o JOIN FETCH o.user")
    Page<StringingOrder> findAllWithUser(Pageable pageable);

    /**
     * 根据状态获取穿线订单并关联查询用户信息（分页）
     */
    @Query("SELECT o FROM StringingOrder o JOIN FETCH o.user WHERE o.status = :status")
    Page<StringingOrder> findByStatusWithUser(String status, Pageable pageable);
}