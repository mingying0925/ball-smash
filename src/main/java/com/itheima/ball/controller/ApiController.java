package com.itheima.ball.controller;

import com.itheima.ball.common.ApiResponse;
import com.itheima.ball.entity.Booking;
import com.itheima.ball.entity.Court;
import com.itheima.ball.exception.BusinessException;
import com.itheima.ball.service.AdminService;
import com.itheima.ball.service.BookingService;
import com.itheima.ball.service.CourtService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {
    @Autowired
    private AdminService adminService;

    @Autowired
    private CourtService courtService;

    @Autowired
    private BookingService bookingService;

    // 登录API
    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@RequestBody Map<String, String> request, HttpSession session) {
        try {
            String username = request.get("username");
            String password = request.get("password");
            adminService.login(username, password);
            session.setAttribute("admin", username);
            Map<String, Object> data = new HashMap<>();
            data.put("username", username);
            return ApiResponse.success(data, "登录成功");
        } catch (BusinessException e) {
            return ApiResponse.badRequest(e.getMessage());
        }
    }

    // 场地管理API
    @GetMapping("/courts")
    public ApiResponse<List<Court>> getAllCourts() {
        return ApiResponse.success(courtService.getAllCourts(), "获取场地列表成功");
    }
    
    @GetMapping("/courts/page")
    public ApiResponse<org.springframework.data.domain.Page<Court>> getCourtsPage(org.springframework.data.domain.Pageable pageable) {
        return ApiResponse.success(courtService.getCourts(pageable), "分页获取场地列表成功");
    }
    
    @GetMapping("/bookings/page")
    public ApiResponse<org.springframework.data.domain.Page<Booking>> getBookingsPage(org.springframework.data.domain.Pageable pageable) {
        return ApiResponse.success(bookingService.getAllBookings(pageable), "分页获取预约列表成功");
    }

    @PutMapping("/courts/{id}")
    public ApiResponse<Court> updateCourtStatus(@PathVariable Long id, @RequestBody Map<String, Integer> request) {
        try {
            Integer status = request.get("status");
            Court court = courtService.updateCourtStatus(id, status);
            return ApiResponse.success(court, "场地状态更新成功");
        } catch (Exception e) {
            return ApiResponse.fail("场地状态更新失败：" + e.getMessage());
        }
    }

    // 预约管理API
    @GetMapping("/bookings")
    public ApiResponse<List<Booking>> getBookingsByDate(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        // 如果日期参数为空，使用当前日期
        LocalDate queryDate = date != null ? date : LocalDate.now();
        return ApiResponse.success(bookingService.getBookingsByDate(queryDate), "获取预约列表成功");
    }

    @PostMapping("/bookings")
    public ApiResponse<Booking> addBooking(@Valid @RequestBody Booking booking) {
        try {
            Booking savedBooking = bookingService.addBooking(booking);
            return ApiResponse.success(savedBooking, "预约成功");
        } catch (Exception e) {
            return ApiResponse.fail("预约失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/bookings/{id}")
    public ApiResponse<Void> cancelBooking(@PathVariable Long id) {
        try {
            bookingService.deleteBooking(id);
            return ApiResponse.success(null, "取消预约成功");
        } catch (Exception e) {
            return ApiResponse.fail("取消预约失败：" + e.getMessage());
        }
    }

    // 根据ID查询预约详情
    @GetMapping("/bookings/{id}")
    public ApiResponse<Booking> getBookingById(@PathVariable Long id) {
        try {
            Booking booking = bookingService.getBookingById(id);
            return ApiResponse.success(booking, "获取预约详情成功");
        } catch (Exception e) {
            return ApiResponse.fail("获取预约详情失败：" + e.getMessage());
        }
    }

    // 按场地和日期查询预约
    @GetMapping("/bookings/court/{courtId}/date/{date}")
    public ApiResponse<List<Booking>> getBookingsByCourtIdAndDate(
            @PathVariable Long courtId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        try {
            List<Booking> bookings = bookingService.getBookingsByCourtIdAndDate(courtId, date);
            return ApiResponse.success(bookings, "按场地和日期查询预约成功");
        } catch (Exception e) {
            return ApiResponse.fail("查询失败：" + e.getMessage());
        }
    }

    // 按预约人姓名查询预约
    @GetMapping("/bookings/booker")
    public ApiResponse<List<Booking>> getBookingsByBookerName(@RequestParam String name) {
        try {
            List<Booking> bookings = bookingService.getBookingsByBookerName(name);
            return ApiResponse.success(bookings, "按预约人查询预约成功");
        } catch (Exception e) {
            return ApiResponse.fail("查询失败：" + e.getMessage());
        }
    }

    // 按日期范围查询预约
    @GetMapping("/bookings/range")
    public ApiResponse<List<Booking>> getBookingsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        try {
            List<Booking> bookings = bookingService.getBookingsByDateRange(startDate, endDate);
            return ApiResponse.success(bookings, "按日期范围查询预约成功");
        } catch (Exception e) {
            return ApiResponse.fail("查询失败：" + e.getMessage());
        }
    }

    // 修改预约信息
    @PutMapping("/bookings/{id}")
    public ApiResponse<Booking> updateBooking(@PathVariable Long id, @Valid @RequestBody Booking updatedBooking) {
        try {
            Booking booking = bookingService.updateBooking(id, updatedBooking);
            return ApiResponse.success(booking, "修改预约成功");
        } catch (Exception e) {
            return ApiResponse.fail("修改预约失败：" + e.getMessage());
        }
    }
}