package com.itheima.ball.controller;

import com.itheima.ball.common.ApiResponse;
import com.itheima.ball.dto.CoachDTO;
import com.itheima.ball.dto.PageDTO;
import com.itheima.ball.entity.Coach;
import com.itheima.ball.service.CoachService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 教练管理API控制器（管理端）.
 * 提供教练信息的CRUD操作接口，需要管理员权限.
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/coaches")
@RequiredArgsConstructor
public class AdminCoachApiController {

    private final CoachService coachService;

    /**
     * 获取所有教练列表（包含隐藏的）.
     */
    @GetMapping
    public ApiResponse<List<CoachDTO>> getAllCoaches() {
        log.debug("管理员获取所有教练列表");
        return ApiResponse.success(CoachDTO.forAdminList(coachService.getAllCoaches()), "获取教练列表成功");
    }

    /**
     * 分页获取教练列表.
     */
    @GetMapping("/page")
    public ApiResponse<PageDTO<CoachDTO>> getCoachesPage(
            @RequestParam(defaultValue = "0") final int page,
            @RequestParam(defaultValue = "10") final int size,
            @RequestParam(required = false) final Integer status) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("sortOrder", "id"));

        Page<Coach> coaches;
        if (status != null) {
            coaches = coachService.getCoachesByStatus(status, pageable);
        } else {
            coaches = coachService.getCoaches(pageable);
        }

        return ApiResponse.success(CoachDTO.forAdminPage(coaches), "获取教练分页数据成功");
    }

    /**
     * 获取教练详情.
     */
    @GetMapping("/{id}")
    public ApiResponse<CoachDTO> getCoachById(@PathVariable final Long id) {
        log.debug("管理员获取教练详情: ID={}", id);
        return ApiResponse.success(CoachDTO.forAdminList(coachService.getCoachById(id)), "获取教练详情成功");
    }

    /**
     * 创建教练.
     */
    @PostMapping
    public ApiResponse<CoachDTO> createCoach(@Valid @RequestBody final Coach coach) {
        log.info("管理员创建教练: {}", coach.getName());
        return ApiResponse.success(CoachDTO.forAdminList(coachService.createCoach(coach)), "教练创建成功");
    }

    /**
     * 更新教练信息.
     */
    @PutMapping("/{id}")
    public ApiResponse<CoachDTO> updateCoach(
            @PathVariable final Long id,
            @RequestBody final Coach coach) {
        log.info("管理员更新教练: ID={}", id);
        return ApiResponse.success(CoachDTO.forAdminList(coachService.updateCoach(id, coach)), "教练更新成功");
    }

    /**
     * 删除教练.
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteCoach(@PathVariable final Long id) {
        log.info("管理员删除教练: ID={}", id);
        coachService.deleteCoach(id);
        return ApiResponse.success(null, "教练删除成功");
    }

    /**
     * 更新教练状态.
     */
    @PatchMapping("/{id}/status")
    public ApiResponse<CoachDTO> updateStatus(
            @PathVariable final Long id,
            @RequestParam final Integer status) {
        log.info("管理员更新教练状态: ID={}, 状态={}", id, status);
        return ApiResponse.success(CoachDTO.forAdminList(coachService.updateStatus(id, status)),
                status == 0 ? "教练已显示" : "教练已隐藏");
    }

    /**
     * 更新教练排序.
     */
    @PatchMapping("/{id}/sort")
    public ApiResponse<CoachDTO> updateSortOrder(
            @PathVariable final Long id,
            @RequestParam final Integer sortOrder) {
        log.info("管理员更新教练排序: ID={}, 排序={}", id, sortOrder);
        return ApiResponse.success(CoachDTO.forAdminList(coachService.updateSortOrder(id, sortOrder)), "教练排序更新成功");
    }

    /**
     * 清除教练缓存.
     */
    @PostMapping("/cache/clear")
    public ApiResponse<Void> clearCache() {
        log.info("管理员清除教练缓存");
        coachService.clearCache();
        return ApiResponse.success(null, "缓存已清除");
    }

    /**
     * 初始化默认教练数据.
     */
    @PostMapping("/init")
    public ApiResponse<Void> initDefaultCoaches() {
        log.info("管理员初始化默认教练数据");
        coachService.initDefaultCoaches();
        return ApiResponse.success(null, "默认教练数据初始化成功");
    }
}
