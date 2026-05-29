package com.itheima.ball.controller;

import com.itheima.ball.common.ApiResponse;
import com.itheima.ball.entity.Booking;
import com.itheima.ball.entity.User;
import com.itheima.ball.repository.BookingRepository;
import com.itheima.ball.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardApiController {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;

    @GetMapping("/booking-trend")
    public ApiResponse<List<Map<String, Object>>> getBookingTrend() {
        LocalDate today = LocalDate.now();
        LocalDate start = today.minusDays(6);
        List<Booking> bookings = bookingRepository.findByDateBetweenOrderByDateAsc(start, today);

        Map<LocalDate, Integer> countMap = new HashMap<>();
        for (int i = 0; i < 7; i++) {
            countMap.put(start.plusDays(i), 0);
        }
        for (Booking b : bookings) {
            if (b.getStatus() != 1) {
                countMap.merge(b.getDate(), 1, Integer::sum);
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate d = start.plusDays(i);
            Map<String, Object> item = new HashMap<>();
            item.put("date", d.toString());
            item.put("label", d.getMonthValue() + "/" + d.getDayOfMonth());
            item.put("count", countMap.getOrDefault(d, 0));
            result.add(item);
        }
        return ApiResponse.success(result, "获取预约走势成功");
    }

    @GetMapping("/user-radar")
    public ApiResponse<Map<String, Object>> getUserRadar() {
        List<User> users = userRepository.findAll();

        int power = 0, speed = 0, technique = 0, stamina = 0, tactic = 0, mental = 0;
        for (User u : users) {
            int bc = u.getBookingCount() != null ? u.getBookingCount() : 0;
            int ml = u.getMemberLevel() != null ? u.getMemberLevel() : 0;
            power += Math.min(bc * 8 + ml * 20, 100);
            speed += Math.min(bc * 6 + ml * 15, 100);
            technique += Math.min(bc * 10 + ml * 18, 100);
            stamina += Math.min(bc * 5 + ml * 22, 100);
            tactic += Math.min(bc * 7 + ml * 16, 100);
            mental += Math.min(bc * 4 + ml * 25, 100);
        }

        int n = Math.max(users.size(), 1);
        Map<String, Object> result = new HashMap<>();
        result.put("indicators", List.of(
                Map.of("name", "力量", "max", 100),
                Map.of("name", "速度", "max", 100),
                Map.of("name", "技巧", "max", 100),
                Map.of("name", "体力", "max", 100),
                Map.of("name", "战术", "max", 100),
                Map.of("name", "心理", "max", 100)
        ));
        result.put("values", List.of(
                power / n, speed / n, technique / n, stamina / n, tactic / n, mental / n
        ));
        return ApiResponse.success(result, "获取用户雷达数据成功");
    }
}
