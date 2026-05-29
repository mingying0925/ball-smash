package com.itheima.ball.dto;

import com.itheima.ball.entity.User;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * 用户数据传输对象.
 * 用于API响应，隐藏敏感信息（如密码）.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {
    
    private Long id;
    private String username;
    private String phone;
    private String email;
    private Integer gender;
    private Integer memberLevel;
    private Integer memberStatus;
    private LocalDateTime memberStartTime;
    private LocalDateTime memberEndTime;
    private Integer memberDiscount;
    private Integer bookingCount;
    private Integer status;
    private LocalDateTime createdAt;
    
    /**
     * 从User实体转换为DTO.
     * @param user 用户实体
     * @return UserDTO
     */
    public static UserDTO fromEntity(final User user) {
        if (user == null) {
            return null;
        }
        return UserDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .phone(user.getPhone())
                .email(user.getEmail())
                .gender(user.getGender())
                .memberLevel(user.getMemberLevel())
                .memberStatus(user.getMemberStatus())
                .memberStartTime(user.getMemberStartTime())
                .memberEndTime(user.getMemberEndTime())
                .memberDiscount(user.getMemberDiscount())
                .bookingCount(user.getBookingCount())
                .status(user.getStatus())
                .createdAt(user.getCreatedAt())
                .build();
    }
    
    /**
     * 获取性别描述.
     * @return 性别描述
     */
    public String getGenderText() {
        if (gender == null) return "未知";
        return switch (gender) {
            case 1 -> "男";
            case 2 -> "女";
            default -> "未知";
        };
    }
    
    /**
     * 获取会员等级描述.
     * @return 会员等级描述
     */
    public String getMemberLevelText() {
        if (memberLevel == null) return "普通用户";
        return memberLevel == 1 ? "会员用户" : "普通用户";
    }
    
    /**
     * 获取会员状态描述.
     * @return 会员状态描述
     */
    public String getMemberStatusText() {
        if (memberStatus == null) return "非会员";
        return switch (memberStatus) {
            case 1 -> "正常";
            case 2 -> "已过期";
            default -> "非会员";
        };
    }
    
    /**
     * 判断是否是有效会员.
     * @return 是否有效会员
     */
    public boolean isActiveMember() {
        return memberLevel != null && memberLevel == 1 
            && memberStatus != null && memberStatus == 1;
    }
}
