package com.itheima.ball.controller;

import com.itheima.ball.common.ApiResponse;
import com.itheima.ball.entity.MemberUpgradeRecord;
import com.itheima.ball.entity.User;
import com.itheima.ball.service.MemberService;
import com.itheima.ball.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@Controller
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private MemberService memberService;

    @GetMapping("/users")
    public String users(final Model model) {
        return "users";
    }

    @GetMapping("/api/admin/users")
    @ResponseBody
    public ApiResponse<Page<User>> getUserList(
            @RequestParam(defaultValue = "0") final int page,
            @RequestParam(defaultValue = "10") final int size,
            @RequestParam(required = false) final Integer status,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") final LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") final LocalDateTime endDate) {
        final Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        final Page<User> userPage = userService.getUserList(status, startDate, endDate, pageable);
        return ApiResponse.success(userPage);
    }

    @PostMapping("/api/admin/users/{id}/status")
    @ResponseBody
    public ApiResponse<User> updateUserStatus(@PathVariable final Long id, @RequestParam final Integer status) {
        final User user = userService.updateUserStatus(id, status);
        return ApiResponse.success(user);
    }

    @PostMapping("/api/admin/users/{id}/upgrade-to-member")
    @ResponseBody
    public ApiResponse<User> upgradeToMember(@PathVariable final Long id,
                                             @RequestParam(required = false) final String reason) {
        final Long operatorId = 1L;
        final String operatorName = "admin";
        final int defaultDurationDays = 365;
        final int defaultDiscount = 80;

        final User user = memberService.upgradeToMember(id, operatorId, operatorName, defaultDurationDays, defaultDiscount, reason);
        return ApiResponse.success(user);
    }

    @PostMapping("/api/admin/users/{id}/member-status")
    @ResponseBody
    public ApiResponse<User> updateMemberStatus(@PathVariable final Long id,
                                                @RequestParam final Integer memberStatus,
                                                @RequestParam(required = false) final String reason) {
        final Long operatorId = 1L;
        final String operatorName = "admin";

        final User user = memberService.updateMemberStatus(id, memberStatus, operatorId, operatorName, reason);
        return ApiResponse.success(user);
    }

    @PostMapping("/api/admin/users/{id}/member-discount")
    @ResponseBody
    public ApiResponse<User> updateMemberDiscount(@PathVariable final Long id,
                                                  @RequestParam final Integer discount,
                                                  @RequestParam(required = false) final String reason) {
        final Long operatorId = 1L;
        final String operatorName = "admin";

        final User user = memberService.updateMemberDiscount(id, discount, operatorId, operatorName, reason);
        return ApiResponse.success(user);
    }

    @GetMapping("/api/admin/users/{userId}/upgrade-records")
    @ResponseBody
    public ApiResponse<Page<MemberUpgradeRecord>> getMemberUpgradeRecords(@PathVariable final Long userId,
                                              @RequestParam(defaultValue = "0") final int page,
                                              @RequestParam(defaultValue = "10") final int size) {
        final Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        final Page<MemberUpgradeRecord> records = memberService.getMemberUpgradeRecords(userId, pageable);
        return ApiResponse.success(records);
    }

    @GetMapping("/api/admin/users/member-list")
    @ResponseBody
    public ApiResponse<Page<User>> getUserListByMemberInfo(@RequestParam(defaultValue = "0") final int page,
                                              @RequestParam(defaultValue = "10") final int size,
                                              @RequestParam(required = false) final Integer memberLevel,
                                              @RequestParam(required = false) final Integer memberStatus) {
        final Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        final Page<User> userPage = userService.getUserListByMemberInfo(memberLevel, memberStatus, pageable);
        return ApiResponse.success(userPage);
    }
}