package com.itheima.ball.service;

import com.itheima.ball.entity.Booking;
import com.itheima.ball.entity.Court;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class BookingServiceTest {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private CourtService courtService;

    private Long courtId1;
    private Long courtId2;
    private Long courtId3;
    private Long courtId4;

    private static final LocalDate BASE_DATE = LocalDate.of(2099, 1, 1);

    @BeforeEach
    void setUp() {
        List<Court> courts = courtService.getAllCourts();
        if (courts.size() >= 4) {
            courtId1 = courts.get(0).getId();
            courtId2 = courts.get(1).getId();
            courtId3 = courts.get(2).getId();
            courtId4 = courts.get(3).getId();
        } else {
            Court c1 = new Court();
            c1.setName("Test Court 1");
            c1.setStatus(0);
            courtId1 = courtService.saveCourt(c1).getId();

            Court c2 = new Court();
            c2.setName("Test Court 2");
            c2.setStatus(0);
            courtId2 = courtService.saveCourt(c2).getId();

            Court c3 = new Court();
            c3.setName("Test Court 3");
            c3.setStatus(0);
            courtId3 = courtService.saveCourt(c3).getId();

            Court c4 = new Court();
            c4.setName("Test Court 4");
            c4.setStatus(0);
            courtId4 = courtService.saveCourt(c4).getId();
        }
    }

    private Booking createBooking(Long courtId, LocalDate date, String timeSlot, String bookerName, String phone) {
        Booking booking = new Booking();
        booking.setCourtId(courtId);
        booking.setDate(date);
        booking.setTimeSlot(timeSlot);
        booking.setBookerName(bookerName);
        booking.setPhone(phone);
        return booking;
    }

    @Test
    void testGetBookingById() {
        Booking booking = createBooking(courtId1, BASE_DATE, "09:00-10:00", "张三", "13800138000");
        Booking saved = bookingService.addBooking(booking);
        assertNotNull(saved.getId());

        Booking found = bookingService.getBookingById(saved.getId());
        assertNotNull(found);
        assertEquals("张三", found.getBookerName());
    }

    @Test
    void testGetBookingByIdNotFound() {
        assertThrows(RuntimeException.class, () -> bookingService.getBookingById(-1L));
    }

    @Test
    void testGetBookingsByDate() {
        LocalDate day1 = BASE_DATE;
        LocalDate day2 = BASE_DATE.plusDays(1);

        bookingService.addBooking(createBooking(courtId1, day1, "09:00-10:00", "用户A", "13800000001"));
        bookingService.addBooking(createBooking(courtId2, day1, "10:00-11:00", "用户B", "13800000002"));
        bookingService.addBooking(createBooking(courtId3, day1, "11:00-12:00", "用户C", "13800000003"));
        bookingService.addBooking(createBooking(courtId4, day1, "13:00-14:00", "用户D", "13800000004"));
        bookingService.addBooking(createBooking(courtId1, day2, "09:00-10:00", "用户E", "13800000005"));

        List<Booking> day1Bookings = bookingService.getBookingsByDate(day1);
        assertNotNull(day1Bookings);
        assertEquals(4, day1Bookings.size());

        List<Booking> day2Bookings = bookingService.getBookingsByDate(day2);
        assertNotNull(day2Bookings);
        assertEquals(1, day2Bookings.size());
    }

    @Test
    void testAddBooking() {
        Booking booking = createBooking(courtId1, BASE_DATE, "14:00-16:00", "测试用户", "13800138000");
        Booking savedBooking = bookingService.addBooking(booking);
        assertNotNull(savedBooking.getId());
        assertEquals(0, savedBooking.getStatus());
        assertEquals(0, savedBooking.getPaymentStatus());
        assertTrue(savedBooking.getOriginalPrice() > 0);
        assertTrue(savedBooking.getFinalPrice() > 0);
    }

    @Test
    void testUpdateBooking() {
        Booking booking = createBooking(courtId1, BASE_DATE, "10:00-12:00", "测试用户", "13800138000");
        Booking savedBooking = bookingService.addBooking(booking);
        assertNotNull(savedBooking.getId());

        savedBooking.setBookerName("修改后的用户");
        Booking updatedBooking = bookingService.updateBooking(savedBooking.getId(), savedBooking);
        assertEquals("修改后的用户", updatedBooking.getBookerName());
    }

    @Test
    void testBookingConflict() {
        LocalDate testDate = BASE_DATE.plusDays(10);
        String timeSlot = "09:00-10:00";

        Booking booking1 = createBooking(courtId1, testDate, timeSlot, "用户1", "13800138001");
        Booking booking2 = createBooking(courtId1, testDate, timeSlot, "用户2", "13800138002");

        bookingService.addBooking(booking1);

        assertThrows(RuntimeException.class, () -> bookingService.addBooking(booking2));
    }

    @Test
    void testCancelBooking() {
        Booking booking = createBooking(courtId1, BASE_DATE.plusDays(20), "09:00-10:00", "取消测试", "13800138000");
        Booking saved = bookingService.addBooking(booking);

        bookingService.cancelBooking(saved.getId());

        Booking cancelled = bookingService.getBookingById(saved.getId());
        assertEquals(1, cancelled.getStatus());
    }

    @Test
    void testDeleteBooking() {
        Booking booking = createBooking(courtId1, BASE_DATE.plusDays(21), "09:00-10:00", "删除测试", "13800138000");
        Booking saved = bookingService.addBooking(booking);
        Long id = saved.getId();

        bookingService.deleteBooking(id);

        assertThrows(RuntimeException.class, () -> bookingService.getBookingById(id));
    }

    @Test
    void testDeleteBookingNotFound() {
        assertThrows(RuntimeException.class, () -> bookingService.deleteBooking(-1L));
    }

    @Test
    void testCompleteBooking() {
        Booking booking = createBooking(courtId1, BASE_DATE.plusDays(22), "09:00-10:00", "完成测试", "13800138000");
        Booking saved = bookingService.addBooking(booking);

        bookingService.completeBooking(saved.getId());

        Booking completed = bookingService.getBookingById(saved.getId());
        assertEquals(2, completed.getStatus());
    }

    @Test
    void testCompleteBookingAlreadyCancelled() {
        Booking booking = createBooking(courtId1, BASE_DATE.plusDays(23), "09:00-10:00", "取消完成测试", "13800138000");
        Booking saved = bookingService.addBooking(booking);
        bookingService.cancelBooking(saved.getId());

        assertThrows(RuntimeException.class, () -> bookingService.completeBooking(saved.getId()));
    }

    @Test
    void testConfirmPayment() {
        Booking booking = createBooking(courtId1, BASE_DATE.plusDays(24), "09:00-10:00", "支付测试", "13800138000");
        Booking saved = bookingService.addBooking(booking);
        assertEquals(0, saved.getPaymentStatus());

        bookingService.confirmPayment(saved.getId());

        Booking paid = bookingService.getBookingById(saved.getId());
        assertEquals(1, paid.getPaymentStatus());
    }

    @Test
    void testConfirmPaymentAlreadyPaid() {
        Booking booking = createBooking(courtId1, BASE_DATE.plusDays(25), "09:00-10:00", "重复支付测试", "13800138000");
        Booking saved = bookingService.addBooking(booking);
        bookingService.confirmPayment(saved.getId());

        assertThrows(RuntimeException.class, () -> bookingService.confirmPayment(saved.getId()));
    }

    @Test
    void testIsBookingConflicted() {
        LocalDate testDate = BASE_DATE.plusDays(30);
        String timeSlot = "09:00-10:00";

        assertFalse(bookingService.isBookingConflicted(courtId1, testDate, timeSlot));

        bookingService.addBooking(createBooking(courtId1, testDate, timeSlot, "冲突测试", "13800138000"));

        assertTrue(bookingService.isBookingConflicted(courtId1, testDate, timeSlot));
        assertFalse(bookingService.isBookingConflicted(courtId2, testDate, timeSlot));
    }

    @Test
    void testGetBookingsByCourtIdAndDate() {
        LocalDate testDate = BASE_DATE.plusDays(40);
        bookingService.addBooking(createBooking(courtId1, testDate, "09:00-10:00", "用户A", "13800000001"));
        bookingService.addBooking(createBooking(courtId1, testDate, "10:00-11:00", "用户B", "13800000002"));
        bookingService.addBooking(createBooking(courtId2, testDate, "09:00-10:00", "用户C", "13800000003"));

        List<Booking> result = bookingService.getBookingsByCourtIdAndDate(courtId1, testDate);
        assertEquals(2, result.size());

        List<Booking> result2 = bookingService.getBookingsByCourtIdAndDate(courtId2, testDate);
        assertEquals(1, result2.size());
    }

    @Test
    void testGetBookingsByBookerName() {
        String uniqueName = "独孤求败2099";
        bookingService.addBooking(createBooking(courtId1, BASE_DATE.plusDays(50), "09:00-10:00", uniqueName, "13800000001"));
        bookingService.addBooking(createBooking(courtId2, BASE_DATE.plusDays(50), "10:00-11:00", uniqueName, "13800000002"));
        bookingService.addBooking(createBooking(courtId3, BASE_DATE.plusDays(50), "11:00-12:00", "李四2099", "13800000003"));

        List<Booking> result = bookingService.getBookingsByBookerName(uniqueName);
        assertEquals(2, result.size());

        List<Booking> result2 = bookingService.getBookingsByBookerName("独孤求败");
        assertEquals(2, result2.size());
    }

    @Test
    void testGetBookingsByCourtId() {
        LocalDate testDate = BASE_DATE.plusDays(60);
        LocalDate nextDay = testDate.plusDays(1);
        bookingService.addBooking(createBooking(courtId1, testDate, "09:00-10:00", "用户A", "13800000001"));
        bookingService.addBooking(createBooking(courtId1, nextDay, "10:00-11:00", "用户B", "13800000002"));

        List<Booking> result = bookingService.getBookingsByCourtId(courtId1).stream()
                .filter(b -> b.getDate().equals(testDate) || b.getDate().equals(nextDay))
                .collect(Collectors.toList());
        assertEquals(2, result.size());
    }

    @Test
    void testGetBookingsByDateRange() {
        LocalDate day1 = BASE_DATE.plusDays(70);
        LocalDate day2 = day1.plusDays(1);
        LocalDate day3 = day1.plusDays(2);

        bookingService.addBooking(createBooking(courtId1, day1, "09:00-10:00", "用户A", "13800000001"));
        bookingService.addBooking(createBooking(courtId2, day2, "10:00-11:00", "用户B", "13800000002"));
        bookingService.addBooking(createBooking(courtId3, day3, "11:00-12:00", "用户C", "13800000003"));

        List<Booking> result = bookingService.getBookingsByDateRange(day1, day2);
        assertEquals(2, result.size());
    }

    @Test
    void testGetBookingsByCourtIdAndDateRange() {
        LocalDate day1 = BASE_DATE.plusDays(80);
        LocalDate day2 = day1.plusDays(1);
        LocalDate day3 = day1.plusDays(2);

        bookingService.addBooking(createBooking(courtId1, day1, "09:00-10:00", "用户A", "13800000001"));
        bookingService.addBooking(createBooking(courtId1, day2, "10:00-11:00", "用户B", "13800000002"));
        bookingService.addBooking(createBooking(courtId2, day1, "09:00-10:00", "用户C", "13800000003"));
        bookingService.addBooking(createBooking(courtId1, day3, "11:00-12:00", "用户D", "13800000004"));

        List<Booking> result = bookingService.getBookingsByCourtIdAndDateRange(courtId1, day1, day2);
        assertEquals(2, result.size());
    }

    @Test
    void testGetAllBookings() {
        bookingService.addBooking(createBooking(courtId1, BASE_DATE.plusDays(90), "09:00-10:00", "分页用户", "13800000001"));

        Pageable pageable = PageRequest.of(0, 10);
        Page<Booking> page = bookingService.getAllBookings(pageable);
        assertNotNull(page);
        assertTrue(page.getTotalElements() >= 1);
    }
}
