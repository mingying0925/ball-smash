package com.itheima.ball.controller;

import com.itheima.ball.common.ApiResponse;
import com.itheima.ball.dto.BookingDTO;
import com.itheima.ball.dto.CourtDTO;
import com.itheima.ball.dto.PageDTO;
import com.itheima.ball.entity.Admin;
import com.itheima.ball.entity.Booking;
import com.itheima.ball.security.JwtUtils;
import com.itheima.ball.security.RedisBlacklistService;
import com.itheima.ball.service.AdminService;
import com.itheima.ball.service.BookingService;
import com.itheima.ball.service.CourtService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApiController {

    private final AdminService adminService;
    private final CourtService courtService;
    private final BookingService bookingService;
    private final JwtUtils jwtUtils;
    private final RedisBlacklistService redisBlacklistService;

    /**
     * 管理员登录.
     */
    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");
        Admin admin = adminService.login(username, password);

        String token = jwtUtils.generateToken(
                admin.getUsername(),
                JwtUtils.ROLE_ADMIN,
                JwtUtils.TYPE_ADMIN);

        Map<String, Object> adminInfo = new HashMap<>();
        adminInfo.put("id", admin.getId());
        adminInfo.put("username", admin.getUsername());

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", adminInfo);
        return ApiResponse.success(data, "登录成功");
    }

    /**
     * 管理员登出：将当前 token 加入 Redis 黑名单.
     * <p>同用户登出逻辑，无需 Authentication，黑名单 TTL 与 token 剩余寿命对齐.</p>
     */
    @PostMapping("/logout")
    public ApiResponse<Void> adminLogout(final HttpServletRequest request) {
        String token = jwtUtils.extractTokenFromRequest(request);
        if (token != null) {
            long remaining = jwtUtils.getRemainingTimeMillis(token);
            redisBlacklistService.addToBlacklist(token, remaining);
        }
        return ApiResponse.success(null, "退出成功");
    }

    /**
     * 获取所有场地列表.
     */
    @GetMapping("/courts")
    public ApiResponse<List<CourtDTO>> getAllCourts() {
        return ApiResponse.success(CourtDTO.fromEntities(courtService.getAllCourts()), "获取场地列表成功");
    }

    /**
     * 分页获取场地列表.
     */
    @GetMapping("/courts/page")
    public ApiResponse<PageDTO<CourtDTO>> getCourtsPage(Pageable pageable) {
        Page<CourtDTO> page = courtService.getCourts(pageable).map(CourtDTO::fromEntity);
        return ApiResponse.success(PageDTO.fromPage(page), "分页获取场地列表成功");
    }

    /**
     * 分页获取预约列表.
     */
    @GetMapping("/bookings/page")
    public ApiResponse<PageDTO<BookingDTO>> getBookingsPage(Pageable pageable) {
        Page<BookingDTO> page = bookingService.getAllBookings(pageable).map(BookingDTO::fromEntity);
        return ApiResponse.success(PageDTO.fromPage(page), "分页获取预约列表成功");
    }

    /**
     * 更新场地状态.
     */
    @PutMapping("/courts/{id}")
    public ApiResponse<CourtDTO> updateCourtStatus(@PathVariable Long id, @RequestBody Map<String, Integer> request) {
        Integer status = request.get("status");
        return ApiResponse.success(CourtDTO.fromEntity(courtService.updateCourtStatus(id, status)), "场地状态更新成功");
    }

    /**
     * 按日期查询预约列表.
     */
    @GetMapping("/bookings")
    public ApiResponse<List<BookingDTO>> getBookingsByDate(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate queryDate = date != null ? date : LocalDate.now();
        return ApiResponse.success(
                BookingDTO.fromEntities(bookingService.getBookingsByDate(queryDate)),
                "获取预约列表成功");
    }

    /**
     * 创建预约.
     */
    @PostMapping("/bookings")
    public ApiResponse<BookingDTO> addBooking(@Valid @RequestBody Booking booking) {
        return ApiResponse.success(BookingDTO.fromEntity(bookingService.addBooking(booking)), "预约成功");
    }

    /**
     * 取消预约.
     */
    @DeleteMapping("/bookings/{id}")
    public ApiResponse<Void> cancelBooking(@PathVariable Long id) {
        bookingService.deleteBooking(id);
        return ApiResponse.success(null, "取消预约成功");
    }

    /**
     * 查询预约详情.
     */
    @GetMapping("/bookings/{id}")
    public ApiResponse<BookingDTO> getBookingById(@PathVariable Long id) {
        return ApiResponse.success(BookingDTO.fromEntity(bookingService.getBookingById(id)), "获取预约详情成功");
    }

    /**
     * 按场地和日期查询预约.
     */
    @GetMapping("/bookings/court/{courtId}/date/{date}")
    public ApiResponse<List<BookingDTO>> getBookingsByCourtIdAndDate(
            @PathVariable Long courtId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ApiResponse.success(
                BookingDTO.fromEntities(bookingService.getBookingsByCourtIdAndDate(courtId, date)),
                "按场地和日期查询预约成功");
    }

    /**
     * 按预约人姓名查询预约.
     */
    @GetMapping("/bookings/booker")
    public ApiResponse<List<BookingDTO>> getBookingsByBookerName(@RequestParam String name) {
        return ApiResponse.success(
                BookingDTO.fromEntities(bookingService.getBookingsByBookerName(name)),
                "按预约人查询预约成功");
    }

    /**
     * 按日期范围查询预约.
     */
    @GetMapping("/bookings/range")
    public ApiResponse<List<BookingDTO>> getBookingsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ApiResponse.success(
                BookingDTO.fromEntities(bookingService.getBookingsByDateRange(startDate, endDate)),
                "按日期范围查询预约成功");
    }

    /**
     * 修改预约信息.
     */
    @PutMapping("/bookings/{id}")
    public ApiResponse<BookingDTO> updateBooking(@PathVariable Long id, @Valid @RequestBody Booking updatedBooking) {
        return ApiResponse.success(
                BookingDTO.fromEntity(bookingService.updateBooking(id, updatedBooking)),
                "修改预约成功");
    }
}
