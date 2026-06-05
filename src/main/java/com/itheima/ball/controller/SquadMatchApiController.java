package com.itheima.ball.controller;

import com.itheima.ball.common.ApiResponse;
import com.itheima.ball.entity.SquadMatch;
import com.itheima.ball.exception.BusinessException;
import com.itheima.ball.security.AuthContext;
import com.itheima.ball.service.SquadMatchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/squads")
@RequiredArgsConstructor
public class SquadMatchApiController {

    private final SquadMatchService squadMatchService;

    @GetMapping
    public ApiResponse<List<SquadMatch>> getSquads() {
        try {
            List<SquadMatch> squads = squadMatchService.getActiveSquads();
            return ApiResponse.success(squads, "获取战局列表成功");
        } catch (BusinessException e) {
            return ApiResponse.fail(e.getCode(), e.getMessage());
        }
    }

    @PostMapping
    public ApiResponse<SquadMatch> createSquad(
            @Valid @RequestBody final SquadMatch squadMatch,
            final Authentication authentication) {
        Long userId = AuthContext.extractUserId(authentication);
        if (userId == null) {
            return ApiResponse.unauthorized("请先登录");
        }
        try {
            SquadMatch created = squadMatchService.createSquad(squadMatch, userId);
            return ApiResponse.created(created, "战局发起成功");
        } catch (BusinessException e) {
            return ApiResponse.fail(e.getCode(), e.getMessage());
        }
    }

    @PostMapping("/{id}/join")
    public ApiResponse<SquadMatch> joinSquad(
            @PathVariable final Long id,
            final Authentication authentication) {
        Long userId = AuthContext.extractUserId(authentication);
        if (userId == null) {
            return ApiResponse.unauthorized("请先登录");
        }
        try {
            SquadMatch updated = squadMatchService.joinSquad(id, userId);
            return ApiResponse.success(updated, "加入战局成功");
        } catch (BusinessException e) {
            return ApiResponse.fail(e.getCode(), e.getMessage());
        }
    }

    @PostMapping("/{id}/leave")
    public ApiResponse<SquadMatch> leaveSquad(
            @PathVariable final Long id,
            final Authentication authentication) {
        Long userId = AuthContext.extractUserId(authentication);
        if (userId == null) {
            return ApiResponse.unauthorized("请先登录");
        }
        try {
            SquadMatch updated = squadMatchService.leaveSquad(id, userId);
            return ApiResponse.success(updated, "已离开战局");
        } catch (BusinessException e) {
            return ApiResponse.fail(e.getCode(), e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> getSquad(
            @PathVariable final Long id) {
        try {
            Map<String, Object> squadInfo = squadMatchService.getSquadById(id);
            return ApiResponse.success(squadInfo, "获取战局详情成功");
        } catch (BusinessException e) {
            return ApiResponse.fail(e.getCode(), e.getMessage());
        }
    }

    @PostMapping("/{id}/quit")
    public ApiResponse<SquadMatch> quitSquad(
            @PathVariable final Long id,
            final Authentication authentication) {
        Long userId = AuthContext.extractUserId(authentication);
        if (userId == null) {
            return ApiResponse.unauthorized("请先登录");
        }
        try {
            SquadMatch updated = squadMatchService.quitSquad(id, userId);
            return ApiResponse.success(updated, "退出战局成功");
        } catch (BusinessException e) {
            return ApiResponse.fail(e.getCode(), e.getMessage());
        }
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<SquadMatch> cancelSquad(
            @PathVariable final Long id,
            final Authentication authentication) {
        Long userId = AuthContext.extractUserId(authentication);
        if (userId == null) {
            return ApiResponse.unauthorized("请先登录");
        }
        try {
            SquadMatch updated = squadMatchService.cancelSquad(id, userId);
            return ApiResponse.success(updated, "解散战局成功");
        } catch (BusinessException e) {
            return ApiResponse.fail(e.getCode(), e.getMessage());
        }
    }
}
