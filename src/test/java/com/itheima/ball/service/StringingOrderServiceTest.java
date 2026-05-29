package com.itheima.ball.service;

import com.itheima.ball.entity.StringingOrder;
import com.itheima.ball.repository.StringingOrderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for StringingOrderService
 */
@SpringBootTest
@Transactional
public class StringingOrderServiceTest {

    @Autowired
    private StringingOrderService stringingOrderService;

    @Autowired
    private StringingOrderRepository stringingOrderRepository;

    @Test
    public void testGenerateOrderNo() {
        String orderNo = stringingOrderService.generateOrderNo();
        assertNotNull(orderNo);
        assertTrue(orderNo.startsWith("XS"));
    }

    @Test
    public void testCreateOrder() {
        StringingOrder order = new StringingOrder();
        order.setStatus("pending");
        StringingOrder saved = stringingOrderService.createOrder(order);
        assertNotNull(saved.getId());
        assertTrue(saved.getOrderNo().startsWith("XS"));
    }

    @Test
    public void testGetOrderById() {
        assertThrows(RuntimeException.class, () -> stringingOrderService.getOrderById(-1L));
    }

    @Test
    public void testUpdateOrderStatus() {
        StringingOrder order = new StringingOrder();
        order.setStatus("pending");
        StringingOrder saved = stringingOrderService.createOrder(order);
        
        StringingOrder updated = stringingOrderService.updateOrderStatus(saved.getId(), "processing", null);
        assertEquals("processing", updated.getStatus());
    }

    @Test
    public void testCanChangeStatus() {
        assertTrue(stringingOrderService.canChangeStatus("pending", "processing"));
        assertTrue(stringingOrderService.canChangeStatus("pending", "cancelled"));
        assertFalse(stringingOrderService.canChangeStatus("completed", "pending"));
    }
}