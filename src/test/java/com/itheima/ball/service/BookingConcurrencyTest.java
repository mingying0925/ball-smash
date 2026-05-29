package com.itheima.ball.service;

import com.itheima.ball.entity.Booking;
import com.itheima.ball.entity.Court;
import com.itheima.ball.entity.User;
import com.itheima.ball.exception.BusinessException;
import com.itheima.ball.repository.BookingRepository;
import com.itheima.ball.repository.CourtRepository;
import com.itheima.ball.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@DisplayName("阶段一：场地防重复预约并发测试")
public class BookingConcurrencyTest {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private CourtRepository courtRepository;

    @Autowired
    private UserRepository userRepository;

    private Long testCourtId;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();

        Court court = new Court();
        court.setName("测试场地");
        court.setStatus(0);
        Court savedCourt = courtRepository.save(court);
        testCourtId = savedCourt.getId();
    }

    private Booking createTestBooking(Long userId, Long courtId, LocalDate date, String timeSlot) {
        Booking booking = new Booking();
        booking.setUserId(userId);
        booking.setCourtId(courtId);
        booking.setDate(date);
        booking.setTimeSlot(timeSlot);
        booking.setBookerName("测试用户");
        booking.setPhone("13800000000");
        return booking;
    }

    @Nested
    @DisplayName("2.1 场地防重复预约")
    class DuplicateBookingPreventionTests {

        @Test
        @DisplayName("同一场地同一时段 - 串行预约第二次应被拒绝")
        void sameCourtSameTime_serialSecond_shouldBeRejected() {
            LocalDate date = LocalDate.of(2099, 12, 31);
            String timeSlot = "10:00-11:00";

            Booking first = createTestBooking(null, testCourtId, date, timeSlot);
            assertDoesNotThrow(() -> bookingService.addBooking(first));

            Booking second = createTestBooking(null, testCourtId, date, timeSlot);
            BusinessException ex = assertThrows(BusinessException.class,
                    () -> bookingService.addBooking(second));
            assertTrue(ex.getMessage().contains("已被预约"));
        }

        @Test
        @DisplayName("10个并发请求抢同一场地同一时段 - 仅1个成功")
        void tenConcurrentBookings_sameSlot_onlyOneSucceeds() throws InterruptedException {
            LocalDate date = LocalDate.of(2099, 12, 31);
            String timeSlot = "14:00-15:00";
            int concurrentRequests = 10;

            ExecutorService executor = Executors.newFixedThreadPool(concurrentRequests);
            CountDownLatch startLatch = new CountDownLatch(1);
            CountDownLatch finishLatch = new CountDownLatch(concurrentRequests);

            AtomicInteger successCount = new AtomicInteger(0);
            AtomicInteger failCount = new AtomicInteger(0);
            List<String> errorMessages = Collections.synchronizedList(new ArrayList<>());

            for (int i = 0; i < concurrentRequests; i++) {
                final int index = i;
                executor.submit(() -> {
                    try {
                        startLatch.await();
                        Booking booking = createTestBooking(null, testCourtId, date, timeSlot);
                        booking.setBookerName("用户" + index);
                        booking.setPhone("1380000" + String.format("%04d", index));
                        bookingService.addBooking(booking);
                        successCount.incrementAndGet();
                    } catch (BusinessException e) {
                        failCount.incrementAndGet();
                        errorMessages.add(e.getMessage());
                    } catch (Exception e) {
                        failCount.incrementAndGet();
                        errorMessages.add(e.getClass().getSimpleName() + ": " + e.getMessage());
                    } finally {
                        finishLatch.countDown();
                    }
                });
            }

            startLatch.countDown();
            finishLatch.await();
            executor.shutdown();

            long actualBookingCount = bookingRepository.findByCourtIdAndDateOrderByTimeSlotAsc(testCourtId, date).size();

            assertEquals(1, actualBookingCount,
                    "同一场地同一时段应只有1条预约记录，实际: " + actualBookingCount);
            assertEquals(1, successCount.get(),
                    "应只有1个请求成功，实际成功: " + successCount.get());
            assertEquals(concurrentRequests - 1, failCount.get(),
                    "其余请求应全部失败");

            System.out.println("=== 场地防重复预约测试结果 ===");
            System.out.println("并发请求数: " + concurrentRequests);
            System.out.println("成功预约: " + successCount.get());
            System.out.println("被拒绝: " + failCount.get());
            System.out.println("数据库记录数: " + actualBookingCount);
        }

        @Test
        @DisplayName("同一场地不同时段 - 应都能预约成功")
        void sameCourtDifferentTime_shouldAllSucceed() {
            LocalDate date = LocalDate.of(2099, 12, 31);

            Booking b1 = createTestBooking(null, testCourtId, date, "09:00-10:00");
            Booking b2 = createTestBooking(null, testCourtId, date, "10:00-11:00");
            Booking b3 = createTestBooking(null, testCourtId, date, "11:00-12:00");

            assertDoesNotThrow(() -> bookingService.addBooking(b1));
            assertDoesNotThrow(() -> bookingService.addBooking(b2));
            assertDoesNotThrow(() -> bookingService.addBooking(b3));

            long count = bookingRepository.findByCourtIdAndDateOrderByTimeSlotAsc(testCourtId, date).size();
            assertEquals(3, count);
        }

        @Test
        @DisplayName("不同场地同一时段 - 应都能预约成功")
        void differentCourtSameTime_shouldAllSucceed() {
            Court court2 = new Court();
            court2.setName("测试场地2");
            court2.setStatus(0);
            Long court2Id = courtRepository.save(court2).getId();

            LocalDate date = LocalDate.of(2099, 12, 31);
            String timeSlot = "10:00-11:00";

            Booking b1 = createTestBooking(null, testCourtId, date, timeSlot);
            Booking b2 = createTestBooking(null, court2Id, date, timeSlot);

            assertDoesNotThrow(() -> bookingService.addBooking(b1));
            assertDoesNotThrow(() -> bookingService.addBooking(b2));
        }
    }
}
