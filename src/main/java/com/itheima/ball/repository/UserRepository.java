package com.itheima.ball.repository;

import com.itheima.ball.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 用户数据访问接口.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * 根据用户名查找用户.
     * @param username 用户名
     * @return 用户对象
     */
    Optional<User> findByUsername(String username);

    /**
     * 根据手机号查找用户.
     * @param phone 手机号
     * @return 用户对象
     */
    Optional<User> findByPhone(String phone);

    /**
     * 根据邮箱查找用户.
     * @param email 邮箱
     * @return 用户对象
     */
    Optional<User> findByEmail(String email);

    /**
     * 检查用户名是否存在.
     * @param username 用户名
     * @return 是否存在
     */
    boolean existsByUsername(String username);

    /**
     * 检查手机号是否存在.
     * @param phone 手机号
     * @return 是否存在
     */
    boolean existsByPhone(String phone);

    /**
     * 检查邮箱是否存在.
     * @param email 邮箱
     * @return 是否存在
     */
    boolean existsByEmail(String email);
    
    /**
     * 根据状态和创建时间范围查询用户列表.
     * @param status 用户状态
     * @param startDate 开始时间
     * @param endDate 结束时间
     * @param pageable 分页参数
     * @return 用户列表
     */
    Page<User> findAllByStatusAndCreatedAtBetween(Integer status, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    
    /**
     * 根据创建时间范围查询用户列表.
     * @param startDate 开始时间
     * @param endDate 结束时间
     * @param pageable 分页参数
     * @return 用户列表
     */
    Page<User> findAllByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    
    /**
     * 根据状态查询用户列表.
     * @param status 用户状态
     * @param pageable 分页参数
     * @return 用户列表
     */
    Page<User> findAllByStatus(Integer status, Pageable pageable);
    
    /**
     * 根据会员等级查询用户列表.
     * @param memberLevel 会员等级
     * @param pageable 分页参数
     * @return 用户列表
     */
    Page<User> findAllByMemberLevel(Integer memberLevel, Pageable pageable);
    
    /**
     * 根据会员状态查询用户列表.
     * @param memberStatus 会员状态
     * @param pageable 分页参数
     * @return 用户列表
     */
    Page<User> findAllByMemberStatus(Integer memberStatus, Pageable pageable);
    
    /**
     * 根据会员等级和状态查询用户列表.
     * @param memberLevel 会员等级
     * @param memberStatus 会员状态
     * @param pageable 分页参数
     * @return 用户列表
     */
    Page<User> findAllByMemberLevelAndMemberStatus(Integer memberLevel, Integer memberStatus, Pageable pageable);
    
    /**
     * 查询会员有效期即将过期的用户.
     * @param endTime 截止时间
     * @param pageable 分页参数
     * @return 用户列表
     */
    Page<User> findAllByMemberStatusAndMemberEndTimeBefore(Integer memberStatus, LocalDateTime endTime, Pageable pageable);
}
