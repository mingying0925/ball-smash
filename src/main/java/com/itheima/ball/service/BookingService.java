package com.itheima.ball.service;

import com.itheima.ball.common.Constants;
import com.itheima.ball.entity.Booking;
import com.itheima.ball.entity.User;
import com.itheima.ball.exception.BusinessException;
import com.itheima.ball.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final UserService userService;
    private final MemberService memberService;

    public List<Booking> getBookingsByDate(final LocalDate date) {
        log.debug("查询{}的预约列表", date);
        return bookingRepository.findByDateOrderByCourtIdAscTimeSlotAsc(date);
    }

    @NonNull
    public Page<Booking> getAllBookings(@NonNull final Pageable pageable) {
        return bookingRepository.findAll(pageable);
    }

    @Transactional
    public Booking addBooking(final Booking booking) {
        log.info("创建预约: 场地ID={}, 日期={}, 时段={}",
                booking.getCourtId(), booking.getDate(), booking.getTimeSlot());

        final int maxRetries = MAX_OPTIMISTIC_RETRY;
        int retryCount = 0;

        while (true) {
            try {
                if (isBookingConflicted(booking.getCourtId(), booking.getDate(), booking.getTimeSlot())) {
                    log.warn("预约冲突: 场地ID={}, 日期={}, 时段={}",
                            booking.getCourtId(), booking.getDate(), booking.getTimeSlot());
                    throw new BusinessException(Constants.HTTP_CONFLICT, "该时间段已被预约");
                }

                calculateBookingPrice(booking);

                booking.setStatus(Constants.BOOKING_STATUS_NORMAL);
                booking.setPaymentStatus(Constants.PAYMENT_STATUS_UNPAID);

                Booking savedBooking = bookingRepository.saveAndFlush(booking);
                log.info("预约创建成功: ID={}", savedBooking.getId());

                return savedBooking;
            } catch (OptimisticLockingFailureException e) {
                retryCount++;
                log.warn("预约乐观锁冲突，重试第{}次", retryCount);
                if (retryCount >= maxRetries) {
                    throw new BusinessException(Constants.HTTP_CONFLICT, "预约冲突，请稍后重试");
                }
                sleepBackoff(retryCount);
            } catch (DataIntegrityViolationException e) {
                log.warn("预约唯一索引冲突: 场地ID={}, 日期={}, 时段={}",
                        booking.getCourtId(), booking.getDate(), booking.getTimeSlot());
                throw new BusinessException(Constants.HTTP_CONFLICT, "该时间段已被预约");
            }
        }
    }

    private static final int MAX_OPTIMISTIC_RETRY = 3;
    private static final long RETRY_BACKOFF_BASE_MS = 50L;

    private void sleepBackoff(int retryCount) {
        long jitter = ThreadLocalRandom.current().nextLong(RETRY_BACKOFF_BASE_MS);
        long sleep = RETRY_BACKOFF_BASE_MS * retryCount + jitter;
        try {
            Thread.sleep(sleep);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
    }

    private void calculateBookingPrice(final Booking booking) {
        int durationMinutes = calculateDurationMinutes(booking.getTimeSlot());

        int originalPrice = Constants.BASE_PRICE_PER_MINUTE * durationMinutes;

        int discountRate = 100;
        if (booking.getUserId() != null) {
            try {
                User user = userService.getUserById(booking.getUserId());
                user = memberService.checkAndUpdateMemberStatus(user);
                if (user.getMemberLevel() == Constants.USER_LEVEL_MEMBER
                        && user.getMemberStatus() == Constants.MEMBER_STATUS_ACTIVE) {
                    discountRate = user.getMemberDiscount();
                    log.debug("用户{}享受会员折扣: {}", user.getId(), discountRate);
                }
            } catch (BusinessException e) {
                log.warn("查询用户信息失败，使用默认价格: {}", e.getMessage());
            }
        }

        int finalPrice = (originalPrice * discountRate) / 100;
        finalPrice = Math.max(finalPrice, 0);

        booking.setOriginalPrice(originalPrice);
        booking.setDiscountRate(discountRate);
        booking.setFinalPrice(finalPrice);

        log.debug("价格计算完成: 原价={}, 折扣={}, 最终价格={}",
                originalPrice, discountRate, finalPrice);
    }

    private int calculateDurationMinutes(final String timeSlot) {
        String[] parts = timeSlot.split("-");
        if (parts.length != 2) {
            throw new BusinessException("时间段格式不正确");
        }

        String startTimeStr = parts[0].trim();
        String endTimeStr = parts[1].trim();

        String[] startParts = startTimeStr.split(":");
        String[] endParts = endTimeStr.split(":");

        if (startParts.length != 2 || endParts.length != 2) {
            throw new BusinessException("时间段格式不正确");
        }

        try {
            int startHour = Integer.parseInt(startParts[0].replaceFirst("^0+(?!$)", ""));
            int startMinute = Integer.parseInt(startParts[1].replaceFirst("^0+(?!$)", ""));
            int endHour = Integer.parseInt(endParts[0].replaceFirst("^0+(?!$)", ""));
            int endMinute = Integer.parseInt(endParts[1].replaceFirst("^0+(?!$)", ""));

            if (startHour < 0 || startHour > 23 || endHour < 0 || endHour > 23) {
                throw new BusinessException("小时值超出有效范围 (0-23)");
            }
            if (startMinute < 0 || startMinute > 59 || endMinute < 0 || endMinute > 59) {
                throw new BusinessException("分钟值超出有效范围 (0-59)");
            }

            int startTotalMinutes = startHour * 60 + startMinute;
            int endTotalMinutes = endHour * 60 + endMinute;

            int duration = endTotalMinutes - startTotalMinutes;
            if (duration <= 0) {
                throw new BusinessException("结束时间必须晚于开始时间");
            }
            return duration;
        } catch (NumberFormatException e) {
            throw new BusinessException("时间段格式不正确");
        }
    }

    @Transactional
    public void cancelBooking(final Long id) {
        log.info("取消预约: ID={}", id);
        Booking booking = getBookingById(id);
        booking.setStatus(Constants.BOOKING_STATUS_CANCELLED);
        bookingRepository.save(booking);
        log.info("预约已取消: ID={}", id);
    }

    @Transactional
    public void deleteBooking(final Long id) {
        log.info("删除预约: ID={}", id);
        if (!bookingRepository.existsById(id)) {
            throw new BusinessException(Constants.HTTP_NOT_FOUND, "预约不存在");
        }
        bookingRepository.deleteById(id);
        log.info("预约已删除: ID={}", id);
    }

    public boolean isBookingConflicted(final Long courtId, final LocalDate date, final String timeSlot) {
        return bookingRepository.existsByCourtIdAndDateAndTimeSlot(courtId, date, timeSlot);
    }

    @NonNull
    public Booking getBookingById(@NonNull final Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new BusinessException(Constants.HTTP_NOT_FOUND, "预约不存在"));
    }

    public List<Booking> getBookingsByCourtIdAndDate(final Long courtId, final LocalDate date) {
        return bookingRepository.findByCourtIdAndDateOrderByTimeSlotAsc(courtId, date);
    }

    public List<Booking> getBookingsByBookerName(final String bookerName) {
        return bookingRepository.findByBookerNameContaining(bookerName);
    }

    public List<Booking> getBookingsByCourtId(final Long courtId) {
        return bookingRepository.findByCourtId(courtId);
    }

    public List<Booking> getBookingsByDateRange(final LocalDate startDate, final LocalDate endDate) {
        return bookingRepository.findByDateBetweenOrderByDateAsc(startDate, endDate);
    }

    public List<Booking> getBookingsByCourtIdAndDateRange(
            final Long courtId, final LocalDate startDate, final LocalDate endDate) {
        return bookingRepository.findByCourtIdAndDateBetweenOrderByDateAscTimeSlotAsc(courtId, startDate, endDate);
    }

    @Transactional
    public Booking updateBooking(final Long id, final Booking updatedBooking) {
        log.info("更新预约: ID={}", id);
        Booking existingBooking = getBookingById(id);

        if (!existingBooking.getCourtId().equals(updatedBooking.getCourtId())
                || !existingBooking.getDate().equals(updatedBooking.getDate())
                || !existingBooking.getTimeSlot().equals(updatedBooking.getTimeSlot())) {
            if (isBookingConflicted(updatedBooking.getCourtId(),
                    updatedBooking.getDate(), updatedBooking.getTimeSlot())) {
                throw new BusinessException(Constants.HTTP_CONFLICT, "该时间段已被预约");
            }
        }

        existingBooking.setCourtId(updatedBooking.getCourtId());
        existingBooking.setDate(updatedBooking.getDate());
        existingBooking.setTimeSlot(updatedBooking.getTimeSlot());
        existingBooking.setBookerName(updatedBooking.getBookerName());
        existingBooking.setPhone(updatedBooking.getPhone());
        existingBooking.setStatus(updatedBooking.getStatus());

        calculateBookingPrice(existingBooking);

        Booking saved = bookingRepository.save(existingBooking);
        log.info("预约更新成功: ID={}", id);
        return saved;
    }

    public List<Booking> getBookingsByUserId(final Long userId) {
        return bookingRepository.findByUserIdOrderByDateDescCreatedAtDesc(userId);
    }

    @Transactional
    public void completeBooking(final Long id) {
        log.info("完成预约: ID={}", id);
        Booking booking = getBookingById(id);
        if (booking.getStatus() != Constants.BOOKING_STATUS_NORMAL) {
            throw new BusinessException("只有正常状态的预约才能完成");
        }
        booking.setStatus(Constants.BOOKING_STATUS_COMPLETED);
        bookingRepository.save(booking);
        log.info("预约已完成: ID={}", id);
    }

    @Transactional
    public void confirmPayment(final Long id) {
        log.info("确认支付: ID={}", id);
        Booking booking = getBookingById(id);
        if (booking.getPaymentStatus() == Constants.PAYMENT_STATUS_PAID) {
            throw new BusinessException("该预约已支付");
        }
        booking.setPaymentStatus(Constants.PAYMENT_STATUS_PAID);
        bookingRepository.save(booking);
        log.info("支付已确认: ID={}", id);
    }
}