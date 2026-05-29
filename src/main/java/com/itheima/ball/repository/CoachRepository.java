package com.itheima.ball.repository;

import com.itheima.ball.entity.Coach;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 教练数据访问接口.
 */
@Repository
public interface CoachRepository extends JpaRepository<Coach, Long> {
    
    /**
     * 根据状态查询教练列表（按排序顺序）.
     * @param status 状态
     * @return 教练列表
     */
    List<Coach> findByStatusOrderBySortOrderAscIdAsc(Integer status);
    
    /**
     * 查询所有可见教练（按排序顺序）.
     * @return 教练列表
     */
    List<Coach> findAllByOrderBySortOrderAscIdAsc();
    
    /**
     * 根据状态分页查询.
     * @param status 状态
     * @param pageable 分页参数
     * @return 教练分页数据
     */
    Page<Coach> findByStatus(Integer status, Pageable pageable);
    
    /**
     * 根据姓名模糊查询.
     * @param name 姓名关键字
     * @return 教练列表
     */
    List<Coach> findByNameContaining(String name);
    
    /**
     * 检查姓名是否存在.
     * @param name 姓名
     * @return 是否存在
     */
    boolean existsByName(String name);
    
    /**
     * 统计可见教练数量.
     * @param status 状态
     * @return 数量
     */
    long countByStatus(Integer status);
}
