package com.itheima.ball.repository;

import com.itheima.ball.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * 预约数据访问接口.
 */
@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByDateOrderByCourtIdAscTimeSlotAsc(LocalDate date);

    boolean existsByCourtIdAndDateAndTimeSlot(Long courtId, LocalDate date, String timeSlot);

    // 支持多条件查询
    List<Booking> findByCourtIdAndDateOrderByTimeSlotAsc(Long courtId, LocalDate date);

    List<Booking> findByBookerNameContaining(String bookerName);

    List<Booking> findByCourtId(Long courtId);

    List<Booking> findByDateBetweenOrderByDateAsc(LocalDate startDate, LocalDate endDate);

    List<Booking> findByCourtIdAndDateBetweenOrderByDateAscTimeSlotAsc(
            Long courtId, LocalDate startDate, LocalDate endDate);

    // 用户端查询方法
    /**
     * 根据用户ID查询所有预约.
     * @param userId 用户ID
     * @return 预约列表
     */
    List<Booking> findByUserIdOrderByDateDescCreatedAtDesc(Long userId);

    /**
     * 根据用户ID和状态查询预约.
     * @param userId 用户ID
     * @param status 状态
     * @return 预约列表
     */
    List<Booking> findByUserIdAndStatusOrderByDateDescCreatedAtDesc(Long userId, Integer status);

    /**
     * 查询用户未来的预约（待使用）.
     * @param userId 用户ID
     * @param date 日期
     * @param status 状态
     * @return 预约列表
     */
    List<Booking> findByUserIdAndDateGreaterThanEqualAndStatusOrderByDateAscTimeSlotAsc(
            Long userId, LocalDate date, Integer status);

    /**
     * 查询用户历史预约（已使用）.
     * @param userId 用户ID
     * @param date 日期
     * @return 预约列表
     */
    List<Booking> findByUserIdAndDateLessThanOrderByDateDescCreatedAtDesc(Long userId, LocalDate date);

    /**
     * 检查用户在指定时间段是否已有预约.
     * @param userId 用户ID
     * @param date 日期
     * @param timeSlot 时间段
     * @param status 状态
     * @return 是否存在
     */
    boolean existsByUserIdAndDateAndTimeSlotAndStatus(
            Long userId, LocalDate date, String timeSlot, Integer status);
}