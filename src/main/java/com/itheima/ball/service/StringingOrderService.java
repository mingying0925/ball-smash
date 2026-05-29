package com.itheima.ball.service;

import com.itheima.ball.entity.StringingOrder;
import com.itheima.ball.exception.BusinessException;
import com.itheima.ball.repository.StringingOrderRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 穿线订单服务实现.
 */
@Service
public class StringingOrderService {
    private final StringingOrderRepository stringingOrderRepository;

    public StringingOrderService(StringingOrderRepository stringingOrderRepository) {
        this.stringingOrderRepository = stringingOrderRepository;
    }

    /**
     * 生成订单号
     * 订单号规则：XS + 年月日时分秒 + 4位唯一序号
     * 使用ThreadLocalRandom提高并发性能，结合纳秒时间减少冲突
     */
    public String generateOrderNo() {
        String uuid = UUID.randomUUID().toString().replace("-", "");
        String uniquePart = uuid.substring(0, 16).toUpperCase();
        return "XS" + uniquePart;
    }

    /**
     * 创建穿线订单
     */
    public StringingOrder createOrder(StringingOrder order) {
        order.setOrderNo(generateOrderNo());
        return stringingOrderRepository.save(order);
    }

    /**
     * 获取所有穿线订单（分页）
     */
    @NonNull
    public Page<StringingOrder> getAllOrders(@NonNull Pageable pageable) {
        return stringingOrderRepository.findAll(pageable);
    }

    /**
     * 根据状态获取穿线订单（分页）
     */
    public Page<StringingOrder> getOrdersByStatus(String status, Pageable pageable) {
        return stringingOrderRepository.findByStatus(status, pageable);
    }

    /**
     * 获取所有穿线订单并关联用户信息（分页）
     */
    public Page<StringingOrder> getAllOrdersWithUser(Pageable pageable) {
        return stringingOrderRepository.findAllWithUser(pageable);
    }

    /**
     * 根据状态获取穿线订单并关联用户信息（分页）
     */
    public Page<StringingOrder> getOrdersByStatusWithUser(String status, Pageable pageable) {
        return stringingOrderRepository.findByStatusWithUser(status, pageable);
    }

    /**
     * 根据用户ID获取穿线订单
     */
    public List<StringingOrder> getOrdersByUserId(Long userId) {
        return stringingOrderRepository.findByUserId(userId);
    }

    /**
     * 根据订单ID获取订单详情
     */
    @NonNull
    public StringingOrder getOrderById(@NonNull Long id) {
        return stringingOrderRepository.findById(id)
                .orElseThrow(() -> new BusinessException("订单不存在"));
    }

    /**
     * 更新订单状态
     */
    public StringingOrder updateOrderStatus(Long id, String status, String adminNotes) {
        StringingOrder order = getOrderById(id);
        
        // 检查状态流转是否合法
        if (!canChangeStatus(order.getStatus(), status)) {
            throw new BusinessException("状态转换不合法: 从 " + order.getStatus() + " 到 " + status);
        }
        
        order.setStatus(status);
        if (adminNotes != null) {
            order.setAdminNotes(adminNotes);
        }
        return stringingOrderRepository.save(order);
    }

    /**
     * 取消订单
     */
    public StringingOrder cancelOrder(Long id) {
        return updateOrderStatus(id, "cancelled", "用户取消订单");
    }

    /**
     * 订单状态流转验证
     */
    public boolean canChangeStatus(String currentStatus, String newStatus) {
        switch (currentStatus) {
            case "pending":
                return "processing".equals(newStatus) || "cancelled".equals(newStatus);
            case "processing":
                return "completed".equals(newStatus) || "cancelled".equals(newStatus);
            case "completed":
            case "cancelled":
                return false;
            default:
                return false;
        }
    }
}