package com.itheima.ball.dto;

import com.itheima.ball.entity.MemberUpgradeRecord;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.time.LocalDateTime;

/**
 * 会员升级记录数据传输对象.
 * 用于API响应（管理端用户管理-会员操作历史）.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemberUpgradeRecordDTO {

    private Long id;
    private Long userId;
    private Integer oldMemberLevel;
    private Integer newMemberLevel;
    private String oldMemberLevelText;
    private String newMemberLevelText;
    private Integer oldMemberStatus;
    private Integer newMemberStatus;
    private String oldMemberStatusText;
    private String newMemberStatusText;
    private Integer oldDiscount;
    private Integer newDiscount;
    private Long operatorId;
    private String operatorName;
    private String reason;
    private LocalDateTime createdAt;

    /**
     * 从MemberUpgradeRecord实体转换为DTO.
     * @param record 升级记录实体
     * @return MemberUpgradeRecordDTO
     */
    public static MemberUpgradeRecordDTO fromEntity(final MemberUpgradeRecord record) {
        if (record == null) {
            return null;
        }
        return MemberUpgradeRecordDTO.builder()
                .id(record.getId())
                .userId(record.getUserId())
                .oldMemberLevel(record.getOldMemberLevel())
                .newMemberLevel(record.getNewMemberLevel())
                .oldMemberLevelText(getMemberLevelText(record.getOldMemberLevel()))
                .newMemberLevelText(getMemberLevelText(record.getNewMemberLevel()))
                .oldMemberStatus(record.getOldMemberStatus())
                .newMemberStatus(record.getNewMemberStatus())
                .oldMemberStatusText(getMemberStatusText(record.getOldMemberStatus()))
                .newMemberStatusText(getMemberStatusText(record.getNewMemberStatus()))
                .oldDiscount(record.getOldDiscount())
                .newDiscount(record.getNewDiscount())
                .operatorId(record.getOperatorId())
                .operatorName(record.getOperatorName())
                .reason(record.getReason())
                .createdAt(record.getCreatedAt())
                .build();
    }

    /**
     * 从Spring Data Page对象转换.
     * @param page Spring Data Page对象
     * @return PageDTO<MemberUpgradeRecordDTO>
     */
    public static PageDTO<MemberUpgradeRecordDTO> fromPage(final Page<MemberUpgradeRecord> page) {
        return PageDTO.fromPage(page, MemberUpgradeRecordDTO::fromEntity);
    }

    private static String getMemberLevelText(final Integer level) {
        if (level == null) {
            return "未知";
        }
        return level == 1 ? "会员" : "普通用户";
    }

    private static String getMemberStatusText(final Integer status) {
        if (status == null) {
            return "未知";
        }
        return switch (status) {
            case 0 -> "非会员";
            case 1 -> "正常";
            case 2 -> "已过期";
            default -> "未知";
        };
    }
}
