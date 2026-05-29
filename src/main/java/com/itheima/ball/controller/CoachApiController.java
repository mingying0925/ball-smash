package com.itheima.ball.controller;

import com.itheima.ball.common.ApiResponse;
import com.itheima.ball.entity.Coach;
import com.itheima.ball.service.CoachService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 教练展示API控制器（用户端）.
 * 提供教练信息的公开查询接口，无需登录即可访问.
 */
@Slf4j
@RestController
@RequestMapping("/api/coaches")
@RequiredArgsConstructor
public class CoachApiController {
    
    private final CoachService coachService;
    
    /**
     * 获取所有可见教练列表.
     * @return 教练列表
     */
    @GetMapping
    public ApiResponse<List<Map<String, Object>>> getCoaches() {
        log.debug("获取教练列表");
        List<Coach> coaches = coachService.getVisibleCoaches();
        
        // 转换为前端需要的格式（隐藏敏感信息如phone）
        List<Map<String, Object>> result = coaches.stream()
                .map(this::toPublicCoachData)
                .collect(Collectors.toList());
        
        return ApiResponse.success(result, "获取教练列表成功");
    }
    
    /**
     * 获取教练详情.
     * @param id 教练ID
     * @return 教练详情
     */
    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> getCoachById(@PathVariable final Long id) {
        log.debug("获取教练详情: ID={}", id);
        Coach coach = coachService.getVisibleCoachById(id);
        return ApiResponse.success(toPublicCoachData(coach), "获取教练详情成功");
    }
    
    /**
     * 获取教练数量.
     * @return 教练数量
     */
    @GetMapping("/count")
    public ApiResponse<Long> getCoachCount() {
        long count = coachService.countVisibleCoaches();
        return ApiResponse.success(count, "获取教练数量成功");
    }
    
    /**
     * 转换为公开数据（隐藏敏感信息）.
     * @param coach 教练实体
     * @return 公开数据Map
     */
    private Map<String, Object> toPublicCoachData(final Coach coach) {
        Map<String, Object> data = new HashMap<>();
        data.put("id", coach.getId());
        data.put("name", coach.getName());
        data.put("level", coach.getLevel());
        data.put("tagline", coach.getTagline());
        data.put("image", coach.getImage());
        data.put("bio", coach.getBio());
        data.put("price", coach.getPrice());
        data.put("specialties", coach.getSpecialties());
        
        // 属性数组（用于雷达图）
        data.put("stats", coach.getStats());
        
        // 单独的属性值（可选）
        data.put("statStrength", coach.getStatStrength());
        data.put("statSpeed", coach.getStatSpeed());
        data.put("statTactics", coach.getStatTactics());
        data.put("statExperience", coach.getStatExperience());
        data.put("statStamina", coach.getStatStamina());
        data.put("statBurst", coach.getStatBurst());
        
        return data;
    }
}
