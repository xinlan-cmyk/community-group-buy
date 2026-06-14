package org.example.service;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import org.example.entity.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 订单消息生产者
 * 使用 Spring Cloud Stream 发送消息
 */
@Service
public class OrderMessageProducer {

    private static final Logger logger = LoggerFactory.getLogger(OrderMessageProducer.class);

    @Autowired
    private StreamBridge streamBridge;

    /**
     * 发送订单创建消息
     */
    @SentinelResource(value = "sendOrderCreatedMessage", 
                      fallback = "sendOrderCreatedFallback",
                      blockHandler = "sendOrderCreatedBlockHandler")
    public void sendOrderCreatedMessage(Order order) {
        try {
            Map<String, Object> headers = new HashMap<>();
            headers.put("partitionKey", order.getUserId() % 3);
            headers.put("messageType", "ORDER_CREATED");
            
            Message<Order> message = MessageBuilder.withPayload(order)
                    .copyHeaders(headers)
                    .build();
            
            streamBridge.send("orderCreated-out-0", message);
            logger.info("订单创建消息发送成功: orderId={}", order.getOrderId());
        } catch (Exception e) {
            logger.error("订单创建消息发送失败: orderId={}, error={}", order.getOrderId(), e.getMessage());
            throw new RuntimeException("消息发送失败", e);
        }
    }

    /**
     * 发送订单支付消息
     */
    @SentinelResource(value = "sendOrderPaidMessage",
                      fallback = "sendOrderPaidFallback",
                      blockHandler = "sendOrderPaidBlockHandler")
    public void sendOrderPaidMessage(Order order) {
        try {
            Map<String, Object> headers = new HashMap<>();
            headers.put("messageType", "ORDER_PAID");
            
            Message<Order> message = MessageBuilder.withPayload(order)
                    .copyHeaders(headers)
                    .build();
            
            streamBridge.send("orderPaid-out-0", message);
            logger.info("订单支付消息发送成功: orderId={}", order.getOrderId());
        } catch (Exception e) {
            logger.error("订单支付消息发送失败: orderId={}, error={}", order.getOrderId(), e.getMessage());
            throw new RuntimeException("消息发送失败", e);
        }
    }

    /**
     * 发送订单取消消息
     */
    @SentinelResource(value = "sendOrderCancelledMessage",
                      fallback = "sendOrderCancelledFallback",
                      blockHandler = "sendOrderCancelledBlockHandler")
    public void sendOrderCancelledMessage(Order order) {
        try {
            Map<String, Object> headers = new HashMap<>();
            headers.put("messageType", "ORDER_CANCELLED");
            
            Message<Order> message = MessageBuilder.withPayload(order)
                    .copyHeaders(headers)
                    .build();
            
            streamBridge.send("orderCancelled-out-0", message);
            logger.info("订单取消消息发送成功: orderId={}", order.getOrderId());
        } catch (Exception e) {
            logger.error("订单取消消息发送失败: orderId={}, error={}", order.getOrderId(), e.getMessage());
            throw new RuntimeException("消息发送失败", e);
        }
    }

    // ========== Fallback 和 BlockHandler 方法 ==========

    public void sendOrderCreatedFallback(Order order, Throwable e) {
        logger.warn("订单创建消息发送降级处理: orderId={}, error={}", order.getOrderId(), e.getMessage());
        // 可以选择存储到本地消息表，后续重试
    }

    public void sendOrderCreatedBlockHandler(Order order, BlockException e) {
        logger.warn("订单创建消息发送被限流: orderId={}, blockType={}", order.getOrderId(), e.getClass().getSimpleName());
    }

    public void sendOrderPaidFallback(Order order, Throwable e) {
        logger.warn("订单支付消息发送降级处理: orderId={}, error={}", order.getOrderId(), e.getMessage());
    }

    public void sendOrderPaidBlockHandler(Order order, BlockException e) {
        logger.warn("订单支付消息发送被限流: orderId={}, blockType={}", order.getOrderId(), e.getClass().getSimpleName());
    }

    public void sendOrderCancelledFallback(Order order, Throwable e) {
        logger.warn("订单取消消息发送降级处理: orderId={}, error={}", order.getOrderId(), e.getMessage());
    }

    public void sendOrderCancelledBlockHandler(Order order, BlockException e) {
        logger.warn("订单取消消息发送被限流: orderId={}, blockType={}", order.getOrderId(), e.getClass().getSimpleName());
    }
}