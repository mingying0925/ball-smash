package com.itheima.ball.dto;

import com.itheima.ball.entity.Booking;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 预约数据传输对象.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingDTO {
    
    private Long id;
    private Long userId;
    private Long courtId;
    private String courtName;
    private LocalDate date;
    private String timeSlot;
    private String bookerName;
    private String phone;
    private Integer status;
    private Integer originalPrice;
    private Integer discountRate;
    private Integer finalPrice;
    private Integer paymentStatus;
    private LocalDateTime createdAt;
    
    // 额外字段
    private Boolean canCancel;
    private String statusText;
    private String paymentStatusText;
    
    /**
     * 从Booking实体转换为DTO.
     * @param booking 预约实体
     * @return BookingDTO
     */
    public static BookingDTO fromEntity(final Booking booking) {
        if (booking == null) {
            return null;
        }
        return BookingDTO.builder()
                .id(booking.getId())
                .userId(booking.getUserId())
                .courtId(booking.getCourtId())
                .date(booking.getDate())
                .timeSlot(booking.getTimeSlot())
                .bookerName(booking.getBookerName())
                .phone(booking.getPhone())
                .status(booking.getStatus())
                .originalPrice(booking.getOriginalPrice())
                .discountRate(booking.getDiscountRate())
                .finalPrice(booking.getFinalPrice())
                .paymentStatus(booking.getPaymentStatus())
                .createdAt(booking.getCreatedAt())
                .statusText(getStatusDescription(booking.getStatus()))
                .paymentStatusText(getPaymentStatusDescription(booking.getPaymentStatus()))
                .build();
    }

    /**
     * 批量转换.
     * @param bookings 预约实体列表
     * @return BookingDTO列表
     */
    public static List<BookingDTO> fromEntities(final List<Booking> bookings) {
        if (bookings == null) {
            return List.of();
        }
        return bookings.stream()
                .map(BookingDTO::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * 从Booking实体转换为DTO，包含场地名称.
     * @param booking 预约实体
     * @param courtName 场地名称
     * @return BookingDTO
     */
    public static BookingDTO fromEntity(final Booking booking, final String courtName) {
        BookingDTO dto = fromEntity(booking);
        if (dto != null) {
            dto.setCourtName(courtName);
        }
        return dto;
    }
    
    /**
     * 获取状态描述.
     * @param status 状态码
     * @return 状态描述
     */
    public static String getStatusDescription(final Integer status) {
        if (status == null) return "未知";
        return switch (status) {
            case 0 -> "待使用";
            case 1 -> "已取消";
            case 2 -> "已完成";
            default -> "未知";
        };
    }
    
    /**
     * 获取支付状态描述.
     * @param paymentStatus 支付状态码
     * @return 支付状态描述
     */
    public static String getPaymentStatusDescription(final Integer paymentStatus) {
        if (paymentStatus == null) return "未支付";
        return paymentStatus == 1 ? "已支付" : "未支付";
    }
    
    /**
     * 获取价格显示（元）.
     * @return 价格显示字符串
     */
    public String getFinalPriceDisplay() {
        if (finalPrice == null) return "¥0.00";
        return String.format("¥%.2f", finalPrice / 100.0);
    }
    
    /**
     * 获取原价显示（元）.
     * @return 原价显示字符串
     */
    public String getOriginalPriceDisplay() {
        if (originalPrice == null) return "¥0.00";
        return String.format("¥%.2f", originalPrice / 100.0);
    }
    
    /**
     * 获取折扣显示.
     * @return 折扣显示字符串
     */
    public String getDiscountDisplay() {
        if (discountRate == null || discountRate == 100) return "无折扣";
        return String.format("%d折", discountRate / 10);
    }
}
