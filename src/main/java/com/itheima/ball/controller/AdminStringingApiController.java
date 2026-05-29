package com.itheima.ball.controller;

import com.itheima.ball.common.ApiResponse;
import com.itheima.ball.entity.StringMaterial;
import com.itheima.ball.entity.StringingOrder;
import com.itheima.ball.service.StringingOrderService;
import com.itheima.ball.service.StringMaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理端穿线服务API控制器，用于处理穿线服务相关的管理操作。
 */
@RestController
@RequestMapping("/api/admin/stringing")
public class AdminStringingApiController {
    /** 线材服务. */
    @Autowired
    private StringMaterialService stringMaterialService;
    /** 穿线订单服务. */
    @Autowired
    private StringingOrderService stringingOrderService;

    /**
     * 获取所有穿线订单（分页），支持按状态筛选。
     *
     * @param status 订单状态，可选参数
     * @param page 页码，默认0
     * @param size 每页大小，默认10
     * @return 包含订单列表的API响应
     */
    @GetMapping("/orders")
    public ApiResponse<Page<StringingOrder>> getAllOrders(
            @RequestParam(required = false) final String status,
            @RequestParam(defaultValue = "0") final int page,
            @RequestParam(defaultValue = "10") final int size) {
        Pageable pageable = PageRequest.of(page, size);
        if (status != null && !status.isEmpty()) {
            return ApiResponse.success(stringingOrderService.getOrdersByStatusWithUser(status, pageable));
        } else {
            return ApiResponse.success(stringingOrderService.getAllOrdersWithUser(pageable));
        }
    }

    /**
     * 获取单个穿线订单详情。
     *
     * @param id 订单ID
     * @return 包含订单详情的API响应
     */
    @GetMapping("/orders/{id}")
    public ApiResponse<StringingOrder> getOrderDetail(@PathVariable final Long id) {
        StringingOrder order = stringingOrderService.getOrderById(id);
        return ApiResponse.success(order);
    }

    /**
     * 更新订单状态。
     *
     * @param id 订单ID
     * @param request 状态更新请求，包含新状态和备注
     * @return 更新后的订单信息或失败响应
     */
    @PutMapping("/orders/{id}/status")
    public ApiResponse<StringingOrder> updateOrderStatus(
            @PathVariable Long id, 
            @RequestBody StatusUpdateRequest request) {
        StringingOrder order = stringingOrderService.updateOrderStatus(
                id, 
                request.getStatus(), 
                request.getNotes());
        return order != null 
                ? ApiResponse.success(order) 
                : ApiResponse.fail("更新订单状态失败");
    }

    /**
     * 获取所有线材列表。
     *
     * @return 包含线材列表的API响应
     */
    @GetMapping("/materials")
    public ApiResponse<List<StringMaterial>> getAllMaterials() {
        return ApiResponse.success(stringMaterialService.getAllMaterials());
    }

    /**
     * 新增线材。
     *
     * @param material 线材信息
     * @return 包含新增线材的API响应
     */
    @PostMapping("/materials")
    public ApiResponse<StringMaterial> addMaterial(@RequestBody final StringMaterial material) {
        StringMaterial savedMaterial = stringMaterialService.addMaterial(material);
        return ApiResponse.success(savedMaterial);
    }

    /**
     * 获取单个线材详情。
     *
     * @param id 线材ID
     * @return 包含线材详情的API响应
     */
    @GetMapping("/materials/{id}")
    public ApiResponse<StringMaterial> getMaterialById(@PathVariable final Long id) {
        StringMaterial material = stringMaterialService.getMaterialById(id);
        return material != null ? ApiResponse.success(material) : ApiResponse.fail("获取线材详情失败");
    }

    /**
     * 更新线材信息。
     *
     * @param id 线材ID
     * @param material 线材信息
     * @return 更新后的线材信息或失败响应
     */
    @PutMapping("/materials/{id}")
    public ApiResponse<StringMaterial> updateMaterial(
            @PathVariable final Long id, 
            @RequestBody final StringMaterial material) {
        StringMaterial updatedMaterial = stringMaterialService.updateMaterial(id, material);
        return updatedMaterial != null 
                ? ApiResponse.success(updatedMaterial) 
                : ApiResponse.fail("更新线材失败");
    }

    /**
     * 更新线材库存。
     *
     * @param id 线材ID
     * @param request 库存更新请求，包含新的库存数量
     * @return 更新后的线材信息或失败响应
     */
    @PutMapping("/materials/{id}/stock")
    public ApiResponse<StringMaterial> updateStock(
            @PathVariable final Long id, 
            @RequestBody final StockUpdateRequest request) {
        StringMaterial material = stringMaterialService.updateStock(
                id, 
                request.getQuantity());
        return material != null 
                ? ApiResponse.success(material) 
                : ApiResponse.fail("更新库存失败");
    }

    /**
     * 状态更新请求参数类，用于接收订单状态更新请求。
     */
    static class StatusUpdateRequest {
        /** 订单状态. */
        private String status;
        /** 管理员备注. */
        private String notes;

        /**
         * 获取订单状态。
         *
         * @return 订单状态
         */
        public String getStatus() {
            return status;
        }

        /**
         * 设置订单状态。
         *
         * @param status 订单状态
         */
        public void setStatus(String status) {
            this.status = status;
        }

        /**
         * 获取管理员备注。
         *
         * @return 管理员备注
         */
        public String getNotes() {
            return notes;
        }

        /**
         * 设置管理员备注。
         *
         * @param notes 管理员备注
         */
        public void setNotes(String notes) {
            this.notes = notes;
        }
    }

    /**
     * 库存更新请求参数类，用于接收库存更新请求。
     */
    static class StockUpdateRequest {
        /** 库存数量. */
        private int quantity;

        /**
         * 获取库存数量。
         *
         * @return 库存数量
         */
        public int getQuantity() {
            return quantity;
        }

        /**
         * 设置库存数量。
         *
         * @param quantity 库存数量
         */
        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }
    }
}