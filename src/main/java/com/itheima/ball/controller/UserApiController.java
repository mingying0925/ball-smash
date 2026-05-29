package com.itheima.ball.controller;

import com.itheima.ball.common.ApiResponse;
import com.itheima.ball.entity.Booking;
import com.itheima.ball.entity.Court;
import com.itheima.ball.entity.User;
import com.itheima.ball.exception.BusinessException;
import com.itheima.ball.repository.BookingRepository;
import com.itheima.ball.repository.MemberUpgradeRecordRepository;
import com.itheima.ball.repository.StringingOrderRepository;
import com.itheima.ball.repository.UserRepository;
import com.itheima.ball.service.BookingService;
import com.itheima.ball.service.CourtService;
import com.itheima.ball.service.MemberService;
import com.itheima.ball.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserApiController {

    private static final int MAX_BOOKING_DAYS = 7;
    private static final int CANCEL_HOURS_BEFORE = 2;

    @Autowired
    private UserService userService;

    @Autowired
    private CourtService courtService;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private MemberService memberService;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MemberUpgradeRecordRepository memberUpgradeRecordRepository;

    @Autowired
    private StringingOrderRepository stringingOrderRepository;

    @Value("${spring.profiles.active:prod}")
    private String activeProfile;

    @PostMapping("/register")
    public ApiResponse<Map<String, Object>> register(@Valid @RequestBody final User user) {
        try {
            User savedUser = userService.register(user);
            Map<String, Object> data = new HashMap<>();
            data.put("id", savedUser.getId());
            data.put("username", savedUser.getUsername());
            return ApiResponse.success(data, "注册成功");
        } catch (BusinessException e) {
            return ApiResponse.fail(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(
            @RequestBody final Map<String, String> request,
            final HttpSession session) {
        try {
            String username = request.get("username");
            String password = request.get("password");
            User user = userService.login(username, password);

            session.setAttribute("userId", user.getId());
            session.setAttribute("user", user.getUsername());
            session.setMaxInactiveInterval(7 * 24 * 60 * 60);

            Map<String, Object> data = buildUserData(user);
            return ApiResponse.success(data, "登录成功");
        } catch (BusinessException e) {
            return ApiResponse.badRequest(e.getMessage());
        }
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(final HttpSession session) {
        session.invalidate();
        return ApiResponse.success(null, "退出成功");
    }

    @GetMapping("/info")
    public ApiResponse<Map<String, Object>> getUserInfo(final HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ApiResponse.fail(401, "请先登录");
        }
        try {
            User user = userService.getUserById(userId);
            Map<String, Object> data = buildUserData(user);
            return ApiResponse.success(data, "获取成功");
        } catch (BusinessException e) {
            return ApiResponse.fail(e.getMessage());
        }
    }

    @PutMapping("/info")
    public ApiResponse<Map<String, Object>> updateUserInfo(
            @RequestBody final User updatedUser,
            final HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ApiResponse.fail(401, "请先登录");
        }
        try {
            User user = userService.updateUser(userId, updatedUser);
            Map<String, Object> data = buildUserData(user);
            return ApiResponse.success(data, "更新成功");
        } catch (BusinessException e) {
            return ApiResponse.fail(e.getMessage());
        }
    }

    @PutMapping("/password")
    public ApiResponse<Void> changePassword(
            @RequestBody final Map<String, String> request,
            final HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ApiResponse.fail(401, "请先登录");
        }
        try {
            String oldPassword = request.get("oldPassword");
            String newPassword = request.get("newPassword");
            userService.changePassword(userId, oldPassword, newPassword);
            return ApiResponse.success(null, "密码修改成功");
        } catch (BusinessException e) {
            return ApiResponse.fail(e.getMessage());
        }
    }

    @GetMapping("/check-username")
    public ApiResponse<Boolean> checkUsername(@RequestParam final String username) {
        boolean available = userService.isUsernameAvailable(username);
        return ApiResponse.success(available, available ? "用户名可用" : "用户名已存在");
    }

    @GetMapping("/check-phone")
    public ApiResponse<Boolean> checkPhone(@RequestParam final String phone) {
        boolean available = userService.isPhoneAvailable(phone);
        return ApiResponse.success(available, available ? "手机号可用" : "手机号已注册");
    }

    @GetMapping("/courts")
    public ApiResponse<List<Court>> getAvailableCourts() {
        List<Court> courts = courtService.getAllCourts();
        List<Court> availableCourts = courts.stream()
                .filter(c -> c.getStatus() == 0)
                .toList();
        return ApiResponse.success(availableCourts, "获取场地列表成功");
    }

    @GetMapping("/courts/status")
    public ApiResponse<Map<String, Object>> getCourtStatus(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate date) {
        LocalDate today = LocalDate.now();
        LocalDate maxDate = today.plusDays(MAX_BOOKING_DAYS);
        if (date.isBefore(today) || date.isAfter(maxDate)) {
            return ApiResponse.fail("只能查看今天到未来7天的场地状态");
        }

        List<Court> courts = courtService.getAllCourts();
        List<Booking> bookings = bookingService.getBookingsByDate(date);

        Map<String, Object> data = new HashMap<>();
        data.put("date", date);
        data.put("courts", courts);
        data.put("bookings", bookings);
        data.put("timeSlots", getTimeSlots());

        return ApiResponse.success(data, "获取场地状态成功");
    }

    @GetMapping("/available-dates")
    public ApiResponse<Map<String, Object>> getAvailableDates() {
        LocalDate today = LocalDate.now();
        Map<String, Object> data = new HashMap<>();
        data.put("startDate", today);
        data.put("endDate", today.plusDays(MAX_BOOKING_DAYS));
        data.put("dates", generateDateList(today, MAX_BOOKING_DAYS));
        return ApiResponse.success(data, "获取可预约日期成功");
    }

    @PostMapping("/bookings")
    public ApiResponse<Booking> createBooking(
            @Valid @RequestBody final Booking booking,
            final HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ApiResponse.fail(401, "请先登录");
        }

        try {
            validateBooking(booking, userId);

            booking.setUserId(userId);
            booking.setStatus(0);

            Booking savedBooking = bookingService.addBooking(booking);

            memberService.incrementBookingCount(userId);

            return ApiResponse.success(savedBooking, "预约成功");
        } catch (BusinessException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.fail("预约失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/bookings/{id}")
    public ApiResponse<Void> cancelBooking(
            @PathVariable final Long id,
            final HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ApiResponse.fail(401, "请先登录");
        }

        try {
            Booking booking = bookingService.getBookingById(id);

            if (!userId.equals(booking.getUserId())) {
                return ApiResponse.fail("只能取消自己的预约");
            }

            validateCancelTime(booking);

            booking.setStatus(1);
            bookingService.updateBooking(id, booking);

            return ApiResponse.success(null, "取消预约成功");
        } catch (BusinessException e) {
            return ApiResponse.fail(e.getMessage());
        }
    }

    @GetMapping("/bookings")
    public ApiResponse<Map<String, Object>> getMyBookings(
            @RequestParam(required = false) final String status,
            final HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ApiResponse.fail(401, "请先登录");
        }

        LocalDate today = LocalDate.now();
        Map<String, Object> data = new HashMap<>();

        List<Booking> upcoming = bookingRepository
                .findByUserIdAndDateGreaterThanEqualAndStatusOrderByDateAscTimeSlotAsc(userId, today, 0);

        List<Booking> history = bookingRepository
                .findByUserIdAndDateLessThanOrderByDateDescCreatedAtDesc(userId, today);

        List<Booking> cancelled = bookingRepository
                .findByUserIdAndStatusOrderByDateDescCreatedAtDesc(userId, 1);

        data.put("upcoming", upcoming);
        data.put("history", history);
        data.put("cancelled", cancelled);

        return ApiResponse.success(data, "获取预约列表成功");
    }

    @GetMapping("/bookings/{id}")
    public ApiResponse<Map<String, Object>> getBookingDetail(
            @PathVariable final Long id,
            final HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ApiResponse.fail(401, "请先登录");
        }

        try {
            Booking booking = bookingService.getBookingById(id);

            if (!userId.equals(booking.getUserId())) {
                return ApiResponse.fail("只能查看自己的预约");
            }

            Court court = courtService.getAllCourts().stream()
                    .filter(c -> c.getId().equals(booking.getCourtId()))
                    .findFirst()
                    .orElse(null);

            Map<String, Object> data = new HashMap<>();
            data.put("booking", booking);
            data.put("court", court);
            data.put("canCancel", canCancelBooking(booking));

            return ApiResponse.success(data, "获取预约详情成功");
        } catch (BusinessException e) {
            return ApiResponse.fail(e.getMessage());
        }
    }

    @DeleteMapping("/dev/clear-all-users")
    public ApiResponse<Map<String, Object>> clearAllUsersDev(final HttpServletRequest request) {
        String remoteAddr = request.getRemoteAddr();
        boolean isLocalhost = "127.0.0.1".equals(remoteAddr)
                || "0:0:0:0:0:0:0:1".equals(remoteAddr)
                || "localhost".equals(request.getRemoteHost());
        boolean isDevProfile = "dev".equals(activeProfile);

        if (!isLocalhost) {
            return ApiResponse.fail(403, "此接口仅限localhost访问");
        }
        if (!isDevProfile) {
            return ApiResponse.fail(403, "此接口仅限开发环境使用，当前环境: " + activeProfile);
        }

        long userCount = userService.getUserList(null, null, null,
                org.springframework.data.domain.PageRequest.of(0, 1)).getTotalElements();
        long bookingCount = bookingRepository.count();
        long upgradeRecordCount = memberUpgradeRecordRepository.count();
        long stringingOrderCount = stringingOrderRepository.count();

        stringingOrderRepository.deleteAll();
        memberUpgradeRecordRepository.deleteAll();
        bookingRepository.deleteAll();
        userRepository.deleteAll();

        Map<String, Object> data = new HashMap<>();
        data.put("deletedUsers", userCount);
        data.put("deletedBookings", bookingCount);
        data.put("deletedUpgradeRecords", upgradeRecordCount);
        data.put("deletedStringingOrders", stringingOrderCount);
        return ApiResponse.success(data, "已清空所有用户数据");
    }

    private Map<String, Object> buildUserData(final User user) {
        Map<String, Object> data = new HashMap<>();
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("phone", user.getPhone());
        data.put("email", user.getEmail());
        data.put("gender", user.getGender());
        data.put("memberLevel", user.getMemberLevel());
        data.put("bookingCount", user.getBookingCount());
        return data;
    }

    private List<String> getTimeSlots() {
        return List.of(
                "08:00-09:00", "09:00-10:00", "10:00-11:00", "11:00-12:00",
                "14:00-15:00", "15:00-16:00", "16:00-17:00", "17:00-18:00",
                "18:00-19:00", "19:00-20:00", "20:00-21:00", "21:00-22:00"
        );
    }

    private List<Map<String, Object>> generateDateList(final LocalDate startDate, final int days) {
        List<Map<String, Object>> dateList = new java.util.ArrayList<>();
        for (int i = 0; i <= days; i++) {
            LocalDate date = startDate.plusDays(i);
            Map<String, Object> item = new HashMap<>();
            item.put("date", date);
            item.put("dayOfWeek", date.getDayOfWeek().getValue());
            item.put("isToday", i == 0);
            dateList.add(item);
        }
        return dateList;
    }

    private void validateBooking(final Booking booking, final Long userId) {
        LocalDate today = LocalDate.now();
        LocalDate maxDate = today.plusDays(MAX_BOOKING_DAYS);

        if (booking.getDate().isBefore(today)) {
            throw new BusinessException("不能预约过去的日期");
        }
        if (booking.getDate().isAfter(maxDate)) {
            throw new BusinessException("只能预约未来7天内的场地");
        }

        if (booking.getDate().equals(today)) {
            String[] timeParts = booking.getTimeSlot().split("-")[0].split(":");
            int hour = Integer.parseInt(timeParts[0]);
            int minute = Integer.parseInt(timeParts[1]);
            LocalTime slotTime = LocalTime.of(hour, minute);
            if (LocalTime.now().plusHours(1).isAfter(slotTime)) {
                throw new BusinessException("需要提前1小时预约");
            }
        }

        boolean hasBooking = bookingRepository.existsByUserIdAndDateAndTimeSlotAndStatus(
                userId, booking.getDate(), booking.getTimeSlot(), 0);
        if (hasBooking) {
            throw new BusinessException("您在该时间段已有预约");
        }

        Court court = courtService.getAllCourts().stream()
                .filter(c -> c.getId().equals(booking.getCourtId()))
                .findFirst()
                .orElseThrow(() -> new BusinessException("场地不存在"));
        if (court.getStatus() != 0) {
            throw new BusinessException("该场地暂不可用");
        }
    }

    private void validateCancelTime(final Booking booking) {
        LocalDateTime bookingDateTime = LocalDateTime.of(
                booking.getDate(),
                LocalTime.parse(booking.getTimeSlot().split("-")[0])
        );
        LocalDateTime cancelDeadline = bookingDateTime.minusHours(CANCEL_HOURS_BEFORE);

        if (LocalDateTime.now().isAfter(cancelDeadline)) {
            throw new BusinessException("需要提前2小时取消预约");
        }
    }

    private boolean canCancelBooking(final Booking booking) {
        if (booking.getStatus() != 0) {
            return false;
        }
        try {
            validateCancelTime(booking);
            return true;
        } catch (BusinessException e) {
            return false;
        }
    }
}