package com.itheima.ball.controller;

import com.itheima.ball.common.ApiResponse;
import com.itheima.ball.dto.MemberUpgradeRecordDTO;
import com.itheima.ball.dto.PageDTO;
import com.itheima.ball.dto.UserDTO;
import com.itheima.ball.service.MemberService;
import com.itheima.ball.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.LocalDateTime;

@Controller
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final MemberService memberService;

    @GetMapping("/users")
    public String users(final Model model) {
        return "users";
    }

    @GetMapping("/api/admin/users")
    @ResponseBody
    public ApiResponse<PageDTO<UserDTO>> getUserList(
            @RequestParam(defaultValue = "0") final int page,
            @RequestParam(defaultValue = "10") final int size,
            @RequestParam(required = false) final Integer status,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") final LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") final LocalDateTime endDate) {
        final Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        final Page<UserDTO> userPage = userService.getUserList(status, startDate, endDate, pageable)
                .map(UserDTO::fromEntity);
        return ApiResponse.success(PageDTO.fromPage(userPage));
    }

    @PostMapping("/api/admin/users/{id}/status")
    @ResponseBody
    public ApiResponse<UserDTO> updateUserStatus(@PathVariable final Long id, @RequestParam final Integer status) {
        return ApiResponse.success(UserDTO.fromEntity(userService.updateUserStatus(id, status)));
    }

    @PostMapping("/api/admin/users/{id}/upgrade-to-member")
    @ResponseBody
    public ApiResponse<UserDTO> upgradeToMember(@PathVariable final Long id,
                                                @RequestParam(required = false) final String reason) {
        final Long operatorId = 1L;
        final String operatorName = "admin";
        final int defaultDurationDays = 365;
        final int defaultDiscount = 80;

        return ApiResponse.success(UserDTO.fromEntity(
                memberService.upgradeToMember(id, operatorId, operatorName, defaultDurationDays, defaultDiscount, reason)));
    }

    @PostMapping("/api/admin/users/{id}/member-status")
    @ResponseBody
    public ApiResponse<UserDTO> updateMemberStatus(@PathVariable final Long id,
                                                   @RequestParam final Integer memberStatus,
                                                   @RequestParam(required = false) final String reason) {
        final Long operatorId = 1L;
        final String operatorName = "admin";

        return ApiResponse.success(UserDTO.fromEntity(
                memberService.updateMemberStatus(id, memberStatus, operatorId, operatorName, reason)));
    }

    @PostMapping("/api/admin/users/{id}/member-discount")
    @ResponseBody
    public ApiResponse<UserDTO> updateMemberDiscount(@PathVariable final Long id,
                                                     @RequestParam final Integer discount,
                                                     @RequestParam(required = false) final String reason) {
        final Long operatorId = 1L;
        final String operatorName = "admin";

        return ApiResponse.success(UserDTO.fromEntity(
                memberService.updateMemberDiscount(id, discount, operatorId, operatorName, reason)));
    }

    @GetMapping("/api/admin/users/{userId}/upgrade-records")
    @ResponseBody
    public ApiResponse<PageDTO<MemberUpgradeRecordDTO>> getMemberUpgradeRecords(@PathVariable final Long userId,
                                              @RequestParam(defaultValue = "0") final int page,
                                              @RequestParam(defaultValue = "10") final int size) {
        final Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ApiResponse.success(MemberUpgradeRecordDTO.fromPage(
                memberService.getMemberUpgradeRecords(userId, pageable)));
    }

    @GetMapping("/api/admin/users/member-list")
    @ResponseBody
    public ApiResponse<PageDTO<UserDTO>> getUserListByMemberInfo(@RequestParam(defaultValue = "0") final int page,
                                              @RequestParam(defaultValue = "10") final int size,
                                              @RequestParam(required = false) final Integer memberLevel,
                                              @RequestParam(required = false) final Integer memberStatus) {
        final Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        final Page<UserDTO> userPage = userService.getUserListByMemberInfo(memberLevel, memberStatus, pageable)
                .map(UserDTO::fromEntity);
        return ApiResponse.success(PageDTO.fromPage(userPage));
    }
}
