package com.itheima.ball.controller;

import com.itheima.ball.common.ApiResponse;
import com.itheima.ball.common.Constants;
import com.itheima.ball.dto.BookingDTO;
import com.itheima.ball.dto.CourtDTO;
import com.itheima.ball.dto.UserDTO;
import com.itheima.ball.entity.Booking;
import com.itheima.ball.entity.Court;
import com.itheima.ball.entity.User;
import com.itheima.ball.exception.BusinessException;
import com.itheima.ball.repository.BookingRepository;
import com.itheima.ball.repository.MemberUpgradeRecordRepository;
import com.itheima.ball.repository.StringingOrderRepository;
import com.itheima.ball.repository.UserRepository;
import com.itheima.ball.security.AuthContext;
import com.itheima.ball.security.JwtUtils;
import com.itheima.ball.security.RedisBlacklistService;
import com.itheima.ball.service.BookingService;
import com.itheima.ball.service.CourtService;
import com.itheima.ball.service.DevOpsGuardService;
import com.itheima.ball.service.MemberService;
import com.itheima.ball.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserApiController {

    private final UserService userService;
    private final CourtService courtService;
    private final BookingService bookingService;
    private final MemberService memberService;
    private final DevOpsGuardService devOpsGuardService;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final MemberUpgradeRecordRepository memberUpgradeRecordRepository;
    private final StringingOrderRepository stringingOrderRepository;
    private final JwtUtils jwtUtils;
    private final RedisBlacklistService redisBlacklistService;

    @PostMapping("/register")
    public ApiResponse<UserDTO> register(@Valid @RequestBody final User user) {
        User savedUser = userService.register(user);
        return ApiResponse.success(UserDTO.fromEntity(savedUser), "注册成功");
    }

    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@RequestBody final Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");
        User user = userService.login(username, password);

        String token = jwtUtils.generateToken(
                String.valueOf(user.getId()),
                JwtUtils.ROLE_USER,
                JwtUtils.TYPE_USER);

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", UserDTO.fromEntity(user));
        return ApiResponse.success(data, "登录成功");
    }

    /**
     * 用户登出：将当前 token 加入 Redis 黑名单.
     * <p>无需 Authentication — 即便 token 已失效也允许调用，确保用户可强制登出.
     * 黑名单 TTL 与 token 剩余寿命对齐，过期后 Redis 自动清理.</p>
     */
    @PostMapping("/logout")
    public ApiResponse<Void> logout(final HttpServletRequest request) {
        String token = jwtUtils.extractTokenFromRequest(request);
        if (token != null) {
            long remaining = jwtUtils.getRemainingTimeMillis(token);
            redisBlacklistService.addToBlacklist(token, remaining);
        }
        return ApiResponse.success(null, "退出成功");
    }

    @GetMapping("/info")
    public ApiResponse<UserDTO> getUserInfo(final Authentication authentication) {
        Long userId = AuthContext.extractUserId(authentication);
        if (userId == null) {
            return ApiResponse.unauthorized("请先登录");
        }
        User user = userService.getUserById(userId);
        return ApiResponse.success(UserDTO.fromEntity(user), "获取成功");
    }

    @PutMapping("/info")
    public ApiResponse<UserDTO> updateUserInfo(
            @RequestBody final User updatedUser,
            final Authentication authentication) {
        Long userId = AuthContext.extractUserId(authentication);
        if (userId == null) {
            return ApiResponse.unauthorized("请先登录");
        }
        return ApiResponse.success(UserDTO.fromEntity(userService.updateUser(userId, updatedUser)), "更新成功");
    }

    @PutMapping("/password")
    public ApiResponse<Void> changePassword(
            @RequestBody final Map<String, String> request,
            final Authentication authentication) {
        Long userId = AuthContext.extractUserId(authentication);
        if (userId == null) {
            return ApiResponse.unauthorized("请先登录");
        }
        String oldPassword = request.get("oldPassword");
        String newPassword = request.get("newPassword");
        userService.changePassword(userId, oldPassword, newPassword);
        return ApiResponse.success(null, "密码修改成功");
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
    public ApiResponse<List<CourtDTO>> getAvailableCourts() {
        List<Court> courts = courtService.getAllCourts();
        List<CourtDTO> availableCourts = courts.stream()
                .filter(c -> c.getStatus() == 0)
                .map(CourtDTO::fromEntity)
                .toList();
        return ApiResponse.success(availableCourts, "获取场地列表成功");
    }

    @GetMapping("/courts/status")
    public ApiResponse<Map<String, Object>> getCourtStatus(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate date) {
        LocalDate today = LocalDate.now();
        LocalDate maxDate = today.plusDays(Constants.MAX_BOOKING_DAYS);
        if (date.isBefore(today) || date.isAfter(maxDate)) {
            return ApiResponse.fail("只能查看今天到未来7天的场地状态");
        }

        List<CourtDTO> courts = CourtDTO.fromEntities(courtService.getAllCourts());
        List<BookingDTO> bookings = BookingDTO.fromEntities(bookingService.getBookingsByDate(date));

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
        data.put("endDate", today.plusDays(Constants.MAX_BOOKING_DAYS));
        data.put("dates", generateDateList(today, Constants.MAX_BOOKING_DAYS));
        return ApiResponse.success(data, "获取可预约日期成功");
    }

    @PostMapping("/bookings")
    public ApiResponse<BookingDTO> createBooking(
            @Valid @RequestBody final Booking booking,
            final Authentication authentication) {
        Long userId = AuthContext.extractUserId(authentication);
        if (userId == null) {
            return ApiResponse.unauthorized("请先登录");
        }

        validateBooking(booking, userId);

        booking.setUserId(userId);
        booking.setStatus(0);

        Booking savedBooking = bookingService.addBooking(booking);

        memberService.incrementBookingCount(userId);

        return ApiResponse.success(BookingDTO.fromEntity(savedBooking), "预约成功");
    }

    @DeleteMapping("/bookings/{id}")
    public ApiResponse<Void> cancelBooking(
            @PathVariable final Long id,
            final Authentication authentication) {
        Long userId = AuthContext.extractUserId(authentication);
        if (userId == null) {
            return ApiResponse.unauthorized("请先登录");
        }

        Booking booking = bookingService.getBookingById(id);

        if (!userId.equals(booking.getUserId())) {
            return ApiResponse.fail("只能取消自己的预约");
        }

        validateCancelTime(booking);

        booking.setStatus(1);
        bookingService.updateBooking(id, booking);

        return ApiResponse.success(null, "取消预约成功");
    }

    @GetMapping("/bookings")
    public ApiResponse<Map<String, Object>> getMyBookings(
            @RequestParam(required = false) final String status,
            final Authentication authentication) {
        Long userId = AuthContext.extractUserId(authentication);
        if (userId == null) {
            return ApiResponse.unauthorized("请先登录");
        }

        LocalDate today = LocalDate.now();
        Map<String, Object> data = new HashMap<>();

        List<BookingDTO> upcoming = BookingDTO.fromEntities(
                bookingRepository.findByUserIdAndDateGreaterThanEqualAndStatusOrderByDateAscTimeSlotAsc(
                        userId, today, 0));

        List<BookingDTO> history = BookingDTO.fromEntities(
                bookingRepository.findByUserIdAndDateLessThanOrderByDateDescCreatedAtDesc(userId, today));

        List<BookingDTO> cancelled = BookingDTO.fromEntities(
                bookingRepository.findByUserIdAndStatusOrderByDateDescCreatedAtDesc(userId, 1));

        data.put("upcoming", upcoming);
        data.put("history", history);
        data.put("cancelled", cancelled);

        return ApiResponse.success(data, "获取预约列表成功");
    }

    @GetMapping("/bookings/{id}")
    public ApiResponse<Map<String, Object>> getBookingDetail(
            @PathVariable final Long id,
            final Authentication authentication) {
        Long userId = AuthContext.extractUserId(authentication);
        if (userId == null) {
            return ApiResponse.unauthorized("请先登录");
        }

        Booking booking = bookingService.getBookingById(id);

        if (!userId.equals(booking.getUserId())) {
            return ApiResponse.fail("只能查看自己的预约");
        }

        Court court = courtService.getAllCourts().stream()
                .filter(c -> c.getId().equals(booking.getCourtId()))
                .findFirst()
                .orElse(null);

        Map<String, Object> data = new HashMap<>();
        data.put("booking", BookingDTO.fromEntity(booking));
        data.put("court", CourtDTO.fromEntity(court));
        data.put("canCancel", canCancelBooking(booking));

        return ApiResponse.success(data, "获取预约详情成功");
    }

    @DeleteMapping("/dev/clear-all-users")
    public ApiResponse<Map<String, Object>> clearAllUsersDev(
            @RequestHeader(value = "X-Dev-Ops-Token", required = false) final String opsToken) {
        // dev 鉴权由 X-Dev-Ops-Token 头独立校验；此处仍接受任意 Authentication（含 null）以维持 dev 端点可达性
        devOpsGuardService.checkDevOpsAccess(opsToken);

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
        LocalDate maxDate = today.plusDays(Constants.MAX_BOOKING_DAYS);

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
            if (LocalTime.now().plusHours(Constants.BOOKING_HOURS_BEFORE).isAfter(slotTime)) {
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
        LocalDateTime cancelDeadline = bookingDateTime.minusHours(Constants.CANCEL_HOURS_BEFORE);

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
