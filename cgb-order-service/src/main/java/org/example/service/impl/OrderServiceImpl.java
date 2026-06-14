package org.example.service.impl;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import org.example.entity.Order;
import org.example.entity.OrderItem;
import org.example.mapper.OrderItemMapper;
import org.example.mapper.OrderMapper;
import org.example.service.OrderMessageProducer;
import org.example.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * 订单服务实现
 */
@Service
public class OrderServiceImpl implements OrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderServiceImpl.class);

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private OrderMessageProducer orderMessageProducer;

    @Override
    public List<Order> findAll() {
        List<Order> orders = orderMapper.findAll();
        orders.forEach(order -> order.setOrderItems(orderItemMapper.findByOrderId(order.getId())));
        return orders;
    }

    @Override
    public Order findById(Integer id) {
        Order order = orderMapper.findById(id);
        if (order != null) {
            order.setOrderItems(orderItemMapper.findByOrderId(id));
        }
        return order;
    }

    @Override
    public Order findByOrderNo(String orderNo) {
        Order order = orderMapper.findByOrderNo(orderNo);
        if (order != null) {
            order.setOrderItems(orderItemMapper.findByOrderId(order.getId()));
        }
        return order;
    }

    @Override
    @SentinelResource(value = "findByUserId", fallback = "findByUserIdFallback")
    public List<Order> findByUserId(Integer userId) {
        List<Order> orders = orderMapper.findByUserId(userId);
        orders.forEach(order -> order.setOrderItems(orderItemMapper.findByOrderId(order.getId())));
        return orders;
    }

    @Override
    public List<Order> findByStatus(Integer status) {
        List<Order> orders = orderMapper.findByStatus(status);
        orders.forEach(order -> order.setOrderItems(orderItemMapper.findByOrderId(order.getId())));
        return orders;
    }

    @Override
    public List<Order> findByLeaderId(Integer leaderId) {
        List<Order> orders = orderMapper.findByLeaderId(leaderId);
        orders.forEach(order -> order.setOrderItems(orderItemMapper.findByOrderId(order.getId())));
        return orders;
    }

    @Override
    @SentinelResource(value = "createOrder", fallback = "createOrderFallback")
    @Transactional
    public Order createOrder(Order order) {
        // 生成订单编号
        String orderId = UUID.randomUUID().toString().replace("-", "").substring(0, 20);
        order.setOrderId(orderId);
        order.setStatus(0); // 待处理

        // 设置创建时间和更新时间
        java.util.Date now = new java.util.Date();
        order.setCreateTime(now);
        order.setUpdateTime(now);

        // 计算订单总金额
        double totalAmount = 0;
        if (order.getOrderItems() != null) {
            for (OrderItem item : order.getOrderItems()) {
                totalAmount += item.getProductPrice() * item.getQuantity();
            }
        }
        order.setTotalAmount(totalAmount);

        // 插入订单
        orderMapper.insert(order);

        // 插入订单商品
        if (order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
            for (OrderItem item : order.getOrderItems()) {
                item.setOrderId(order.getId());
            }
            orderItemMapper.batchInsert(order.getOrderItems());
        }

        // 发送订单创建消息
        try {
            orderMessageProducer.sendOrderCreatedMessage(order);
        } catch (Exception e) {
            logger.warn("发送订单创建消息失败，但订单已创建: orderId={}", orderId);
        }

        return order;
    }

    @Override
    public int update(Order order) {
        return orderMapper.update(order);
    }

    @Override
    @Transactional
    public int updateStatus(Integer id, Integer status) {
        int result = orderMapper.updateStatus(id, status);

        // 如果是支付成功，发送支付消息
        if (status == 1) { // 假设 1 是已支付状态
            Order order = findById(id);
            if (order != null) {
                try {
                    orderMessageProducer.sendOrderPaidMessage(order);
                } catch (Exception e) {
                    logger.warn("发送订单支付消息失败: orderId={}", order.getOrderId());
                }
            }
        }

        return result;
    }

    @Override
    public void updateOrderStatus(Integer orderId, String status) {
        int statusCode;
        switch (status) {
            case "PENDING_PAYMENT":
                statusCode = 1;
                break;
            case "PAID":
                statusCode = 2;
                break;
            case "DELIVERED":
                statusCode = 3;
                break;
            case "COMPLETED":
                statusCode = 4;
                break;
            case "CANCELLED":
                statusCode = -1;
                break;
            case "FAILED":
                statusCode = -2;
                break;
            default:
                statusCode = 0;
        }
        orderMapper.updateStatus(orderId, statusCode);
    }

    @Override
    @Transactional
    public int delete(Integer id) {
        orderItemMapper.deleteByOrderId(id);
        return orderMapper.delete(id);
    }

    // Fallback 方法
    public List<Order> findByUserIdFallback(Integer userId, Throwable e) {
        logger.warn("查询订单降级处理: userId={}, error={}", userId, e.getMessage());
        return List.of();
    }

    public Order createOrderFallback(Order order, Throwable e) {
        logger.warn("创建订单降级处理: error={}", e.getMessage());
        throw new RuntimeException("订单服务暂时不可用");
    }
}