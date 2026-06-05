package com.itheima.ball.dto;

import com.itheima.ball.entity.Coach;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 教练数据传输对象.
 * 提供两种构造方式：
 * <ul>
 *   <li>{@link #forPublic(Coach)} - 用户端展示用，隐藏 phone</li>
 *   <li>{@link #forAdminList(Coach)} - 管理端列表/详情用，包含 phone</li>
 * </ul>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CoachDTO {

    private Long id;
    private String name;
    private Integer level;
    private String tagline;
    private String image;
    private String bio;
    private Integer price;
    private String priceDisplay;
    private Integer statStrength;
    private Integer statSpeed;
    private Integer statTactics;
    private Integer statExperience;
    private Integer statStamina;
    private Integer statBurst;
    private int[] stats;
    private String specialties;
    private String phone;
    private Integer status;
    private String statusText;
    private Integer sortOrder;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * 公开数据（用户端）：隐藏手机号等敏感信息.
     * @param coach 教练实体
     * @return CoachDTO
     */
    public static CoachDTO forPublic(final Coach coach) {
        if (coach == null) {
            return null;
        }
        return baseBuilder(coach)
                .phone(null)
                .statusText(coach.isVisible() ? "显示" : "隐藏")
                .build();
    }

    /**
     * 管理端数据：包含手机号等管理信息.
     * @param coach 教练实体
     * @return CoachDTO
     */
    public static CoachDTO forAdminList(final Coach coach) {
        if (coach == null) {
            return null;
        }
        return baseBuilder(coach)
                .statusText(coach.getStatus() != null && coach.getStatus() == 0 ? "显示" : "隐藏")
                .build();
    }

    /**
     * 通用字段填充.
     */
    private static CoachDTOBuilder baseBuilder(final Coach coach) {
        return CoachDTO.builder()
                .id(coach.getId())
                .name(coach.getName())
                .level(coach.getLevel())
                .tagline(coach.getTagline())
                .image(coach.getImage())
                .bio(coach.getBio())
                .price(coach.getPrice())
                .priceDisplay(coach.getPriceDisplay())
                .statStrength(coach.getStatStrength())
                .statSpeed(coach.getStatSpeed())
                .statTactics(coach.getStatTactics())
                .statExperience(coach.getStatExperience())
                .statStamina(coach.getStatStamina())
                .statBurst(coach.getStatBurst())
                .stats(coach.getStats())
                .specialties(coach.getSpecialties())
                .phone(coach.getPhone())
                .status(coach.getStatus())
                .sortOrder(coach.getSortOrder())
                .createdAt(coach.getCreatedAt())
                .updatedAt(coach.getUpdatedAt());
    }

    /**
     * 批量转换（公开数据）.
     */
    public static List<CoachDTO> forPublicList(final List<Coach> coaches) {
        if (coaches == null) {
            return List.of();
        }
        return coaches.stream()
                .map(CoachDTO::forPublic)
                .collect(Collectors.toList());
    }

    /**
     * 批量转换（管理端数据）.
     */
    public static List<CoachDTO> forAdminList(final List<Coach> coaches) {
        if (coaches == null) {
            return List.of();
        }
        return coaches.stream()
                .map(CoachDTO::forAdminList)
                .collect(Collectors.toList());
    }

    /**
     * Spring Data Page 转 PageDTO（公开数据）.
     */
    public static PageDTO<CoachDTO> forPublicPage(final Page<Coach> page) {
        return PageDTO.fromPage(page, CoachDTO::forPublic);
    }

    /**
     * Spring Data Page 转 PageDTO（管理端数据）.
     */
    public static PageDTO<CoachDTO> forAdminPage(final Page<Coach> page) {
        return PageDTO.fromPage(page, CoachDTO::forAdminList);
    }
}
