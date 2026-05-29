package com.itheima.ball.controller;

import com.itheima.ball.common.ApiResponse;
import com.itheima.ball.entity.StringMaterial;
import com.itheima.ball.entity.StringingOrder;
import com.itheima.ball.exception.BusinessException;
import com.itheima.ball.service.StringingConfigService;
import com.itheima.ball.service.StringingOrderService;
import com.itheima.ball.service.StringMaterialService;
import com.itheima.ball.common.Constants;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 用户端穿线服务API控制器.
 */
@Slf4j
@RestController
@RequestMapping("/api/stringing")
public class StringingApiController {
    @Autowired
    private StringMaterialService stringMaterialService;
    @Autowired
    private StringingOrderService stringingOrderService;
    @Autowired
    private StringingConfigService stringingConfigService;

    /**
     * 获取可用线材列表
     */
    @GetMapping("/materials")
    public ApiResponse<List<StringMaterial>> getMaterials() {
        return ApiResponse.success(stringMaterialService.getActiveMaterials());
    }

    /**
     * 计算价格
     */
    @PostMapping("/calculate")
    public ApiResponse<BigDecimal> calculatePrice(@RequestBody PriceCalculateRequest request) {
        // 获取线材价格
        StringMaterial material = stringMaterialService.getMaterialByName(request.getStringType());
        if (material == null) {
            return ApiResponse.badRequest("线材类型不存在");
        }
        
        BigDecimal stringPrice = material.getPrice();
        if (stringPrice == null) {
            stringPrice = BigDecimal.ZERO;
        }
        
        // 获取基础服务费
        Integer baseServiceFee = stringingConfigService.getConfigIntValue("base_service_fee") != null ? 
                stringingConfigService.getConfigIntValue("base_service_fee") : 20;
        Integer rushServiceFee = stringingConfigService.getConfigIntValue("rush_service_fee") != null ? 
                stringingConfigService.getConfigIntValue("rush_service_fee") : 15;
        Integer deliveryFee = stringingConfigService.getConfigIntValue("delivery_fee") != null ? 
                stringingConfigService.getConfigIntValue("delivery_fee") : 10;

        // 计算总价
        BigDecimal total = stringPrice.add(BigDecimal.valueOf(baseServiceFee));

        // 服务类型附加费
        if ("邮寄服务".equals(request.getServiceType())) {
            total = total.add(BigDecimal.valueOf(deliveryFee));
        }

        // 加急服务费
        if (request.isRush()) {
            total = total.add(BigDecimal.valueOf(rushServiceFee));
        }

        return ApiResponse.success(total);
    }

    /**
     * 创建穿线订单
     */
    @PostMapping("/orders")
    public ApiResponse<StringingOrder> createOrder(@RequestBody StringingOrder order, HttpSession session) {
        Long userId = (Long) session.getAttribute(Constants.SESSION_USER_ID);
        if (userId == null) {
            return ApiResponse.unauthorized("请先登录");
        }
        order.setUserId(userId);
        StringingOrder createdOrder = stringingOrderService.createOrder(order);
        return ApiResponse.success(createdOrder);
    }

    /**
     * 获取我的订单
     */
    @GetMapping("/orders/my")
    public ApiResponse<List<StringingOrder>> getMyOrders(@RequestParam(required = false) Long userId, HttpSession session) {
        if (userId == null) {
            Object sessionUserId = session.getAttribute(Constants.SESSION_USER_ID);
            if (sessionUserId != null) {
                userId = (Long) sessionUserId;
            }
        }
        if (userId == null) {
            return ApiResponse.unauthorized("请先登录");
        }
        try {
            List<StringingOrder> orders = stringingOrderService.getOrdersByUserId(userId);
            return ApiResponse.success(orders);
        } catch (Exception e) {
            if (log.isErrorEnabled()) {
                log.error("获取我的订单失败: {}", e.getMessage(), e);
            }
            return ApiResponse.fail("获取订单列表失败，请稍后重试");
        }
    }

    /**
     * 获取订单详情
     */
    @GetMapping("/orders/{id}")
    public ApiResponse<StringingOrder> getOrderDetail(@PathVariable Long id) {
        try {
            StringingOrder order = stringingOrderService.getOrderById(id);
            if (order == null) {
                return ApiResponse.notFound("订单不存在");
            }
            return ApiResponse.success(order);
        } catch (Exception e) {
            log.error("获取订单详情失败: {}", e.getMessage());
            return ApiResponse.fail("获取订单详情失败，请稍后重试");
        }
    }

    /**
     * 取消订单
     */
    @PutMapping("/orders/{id}/cancel")
    public ApiResponse<StringingOrder> cancelOrder(@PathVariable Long id) {
        try {
            StringingOrder order = stringingOrderService.cancelOrder(id);
            if (order == null) {
                return ApiResponse.notFound("订单不存在或无法取消");
            }
            return ApiResponse.success(order);
        } catch (BusinessException e) {
            return ApiResponse.fail(e.getMessage());
        } catch (Exception e) {
            log.error("取消订单失败: {}", e.getMessage());
            return ApiResponse.fail("取消订单失败，请稍后重试");
        }
    }

    /**
     * 价格计算请求参数
     */
    static class PriceCalculateRequest {
        private String stringType;
        private String serviceType;
        private boolean isRush;

        // getter和setter
        public String getStringType() {
            return stringType;
        }

        public void setStringType(String stringType) {
            this.stringType = stringType;
        }

        public String getServiceType() {
            return serviceType;
        }

        public void setServiceType(String serviceType) {
            this.serviceType = serviceType;
        }

        public boolean isRush() {
            return isRush;
        }

        public void setRush(boolean rush) {
            isRush = rush;
        }
    }
}