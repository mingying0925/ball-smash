package com.itheima.ball.controller;

import com.itheima.ball.common.ApiResponse;
import com.itheima.ball.entity.Coach;
import com.itheima.ball.service.CoachService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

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
     * @return 教练列表
     */
    @GetMapping
    public ApiResponse<List<Coach>> getAllCoaches() {
        log.debug("管理员获取所有教练列表");
        List<Coach> coaches = coachService.getAllCoaches();
        return ApiResponse.success(coaches, "获取教练列表成功");
    }
    
    /**
     * 分页获取教练列表.
     * @param page 页码（从0开始）
     * @param size 每页大小
     * @param status 状态筛选（可选）
     * @return 分页教练数据
     */
    @GetMapping("/page")
    public ApiResponse<Page<Coach>> getCoachesPage(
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
        
        return ApiResponse.success(coaches, "获取教练分页数据成功");
    }
    
    /**
     * 获取教练详情.
     * @param id 教练ID
     * @return 教练详情
     */
    @GetMapping("/{id}")
    public ApiResponse<Coach> getCoachById(@PathVariable final Long id) {
        log.debug("管理员获取教练详情: ID={}", id);
        Coach coach = coachService.getCoachById(id);
        return ApiResponse.success(coach, "获取教练详情成功");
    }
    
    /**
     * 创建教练.
     * @param coach 教练信息
     * @return 创建后的教练
     */
    @PostMapping
    public ApiResponse<Coach> createCoach(@Valid @RequestBody final Coach coach) {
        log.info("管理员创建教练: {}", coach.getName());
        Coach created = coachService.createCoach(coach);
        return ApiResponse.success(created, "教练创建成功");
    }
    
    /**
     * 更新教练信息.
     * @param id 教练ID
     * @param coach 教练信息
     * @return 更新后的教练
     */
    @PutMapping("/{id}")
    public ApiResponse<Coach> updateCoach(
            @PathVariable final Long id,
            @RequestBody final Coach coach) {
        log.info("管理员更新教练: ID={}", id);
        Coach updated = coachService.updateCoach(id, coach);
        return ApiResponse.success(updated, "教练更新成功");
    }
    
    /**
     * 删除教练.
     * @param id 教练ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteCoach(@PathVariable final Long id) {
        log.info("管理员删除教练: ID={}", id);
        coachService.deleteCoach(id);
        return ApiResponse.success(null, "教练删除成功");
    }
    
    /**
     * 更新教练状态.
     * @param id 教练ID
     * @param status 新状态 (0-显示, 1-隐藏)
     * @return 更新后的教练
     */
    @PatchMapping("/{id}/status")
    public ApiResponse<Coach> updateStatus(
            @PathVariable final Long id,
            @RequestParam final Integer status) {
        log.info("管理员更新教练状态: ID={}, 状态={}", id, status);
        Coach updated = coachService.updateStatus(id, status);
        return ApiResponse.success(updated, status == 0 ? "教练已显示" : "教练已隐藏");
    }
    
    /**
     * 更新教练排序.
     * @param id 教练ID
     * @param sortOrder 排序值
     * @return 更新后的教练
     */
    @PatchMapping("/{id}/sort")
    public ApiResponse<Coach> updateSortOrder(
            @PathVariable final Long id,
            @RequestParam final Integer sortOrder) {
        log.info("管理员更新教练排序: ID={}, 排序={}", id, sortOrder);
        Coach updated = coachService.updateSortOrder(id, sortOrder);
        return ApiResponse.success(updated, "教练排序更新成功");
    }
    
    /**
     * 清除教练缓存.
     * @return 操作结果
     */
    @PostMapping("/cache/clear")
    public ApiResponse<Void> clearCache() {
        log.info("管理员清除教练缓存");
        coachService.clearCache();
        return ApiResponse.success(null, "缓存已清除");
    }
    
    /**
     * 初始化默认教练数据.
     * @return 操作结果
     */
    @PostMapping("/init")
    public ApiResponse<Void> initDefaultCoaches() {
        log.info("管理员初始化默认教练数据");
        coachService.initDefaultCoaches();
        return ApiResponse.success(null, "默认教练数据初始化成功");
    }
}
