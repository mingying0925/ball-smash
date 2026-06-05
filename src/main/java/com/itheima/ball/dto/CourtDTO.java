package com.itheima.ball.dto;

import com.itheima.ball.entity.Court;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 场地数据传输对象.
 * 用于API响应，隐藏不必要的数据库细节.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourtDTO {

    private Long id;
    private String name;
    private Integer status;
    private String statusText;

    /**
     * 从Court实体转换为DTO.
     * @param court 场地实体
     * @return CourtDTO
     */
    public static CourtDTO fromEntity(final Court court) {
        if (court == null) {
            return null;
        }
        return CourtDTO.builder()
                .id(court.getId())
                .name(court.getName())
                .status(court.getStatus())
                .statusText(getStatusDescription(court.getStatus()))
                .build();
    }

    /**
     * 批量转换.
     * @param courts 场地实体列表
     * @return CourtDTO列表
     */
    public static List<CourtDTO> fromEntities(final List<Court> courts) {
        if (courts == null) {
            return List.of();
        }
        return courts.stream()
                .map(CourtDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * 从Spring Data Page对象转换.
     * @param page Spring Data Page对象
     * @return PageDTO<CourtDTO>
     */
    public static PageDTO<CourtDTO> fromPage(final Page<Court> page) {
        return PageDTO.fromPage(page, CourtDTO::fromEntity);
    }

    /**
     * 获取场地状态描述.
     * @param status 状态码
     * @return 状态描述
     */
    public static String getStatusDescription(final Integer status) {
        if (status == null) {
            return "未知";
        }
        return switch (status) {
            case 0 -> "可用";
            case 1 -> "维护中";
            case 2 -> "已停用";
            default -> "未知";
        };
    }

    /**
     * 判断场地是否可用.
     * @return 是否可用
     */
    public boolean isAvailable() {
        return status != null && status == 0;
    }
}
