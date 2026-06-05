package com.itheima.ball.controller;

import com.itheima.ball.common.ApiResponse;
import com.itheima.ball.dto.CoachDTO;
import com.itheima.ball.service.CoachService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 教练展示API控制器（用户端）.
 * 提供教练信息的公开查询接口，无需登录即可访问.
 * <p>统一使用 {@link CoachDTO#forPublic} 视图，
 * 与管理端的 {@code forAdminList} 严格区分：</p>
 * <ul>
 *   <li>公开视图：隐藏手机号、排序、管理标记等敏感信息</li>
 *   <li>管理视图：包含手机号、状态、排序等管理字段</li>
 * </ul>
 */
@Slf4j
@RestController
@RequestMapping("/api/coaches")
@RequiredArgsConstructor
public class CoachApiController {

    private final CoachService coachService;

    /**
     * 获取所有可见教练列表.
     * @return 教练列表（公开视图）
     */
    @GetMapping
    public ApiResponse<List<CoachDTO>> getCoaches() {
        log.debug("获取教练列表");
        List<CoachDTO> coaches = CoachDTO.forPublicList(coachService.getVisibleCoaches());
        return ApiResponse.success(coaches, "获取教练列表成功");
    }

    /**
     * 获取教练详情.
     * @param id 教练ID
     * @return 教练详情（公开视图）
     */
    @GetMapping("/{id}")
    public ApiResponse<CoachDTO> getCoachById(@PathVariable final Long id) {
        log.debug("获取教练详情: ID={}", id);
        CoachDTO coach = CoachDTO.forPublic(coachService.getVisibleCoachById(id));
        return ApiResponse.success(coach, "获取教练详情成功");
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
}
