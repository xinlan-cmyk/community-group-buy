package org.example.service;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import org.example.entity.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Service;

import java.util.function.Consumer;

/**
 * 订单消息消费者
 * 使用 Spring Cloud Stream 接收消息
 */
@Service
public class OrderMessageConsumer {

    private static final Logger logger = LoggerFactory.getLogger(OrderMessageConsumer.class);

    @Autowired
    private OrderService orderService;

    /**
     * 处理订单送达消息
     */
    @Bean
    @SentinelResource(value = "orderDeliveredConsumer",
                      fallback = "orderDeliveredFallback",
                      blockHandler = "orderDeliveredBlockHandler")
    public Consumer<Message<Order>> orderDelivered() {
        return message -> {
            Order order = message.getPayload();
            logger.info("接收到订单送达消息: orderId={}", order.getId());
            
            try {
                orderService.updateOrderStatus(order.getId(), "DELIVERED");
                logger.info("订单送达消息处理成功: orderId={}", order.getId());
            } catch (Exception e) {
                logger.error("处理订单送达消息失败: orderId={}, error={}", order.getId(), e.getMessage());
                throw new RuntimeException("处理订单送达消息失败", e);
            }
        };
    }

    /**
     * 处理库存扣减成功消息
     */
    @Bean
    @SentinelResource(value = "inventoryDeductedConsumer",
                      fallback = "inventoryDeductedFallback",
                      blockHandler = "inventoryDeductedBlockHandler")
    public Consumer<Message<Order>> inventoryDeducted() {
        return message -> {
            Order order = message.getPayload();
            logger.info("接收到库存扣减成功消息: orderId={}", order.getId());
            
            try {
                // 更新订单状态为待支付
                orderService.updateOrderStatus(order.getId(), "PENDING_PAYMENT");
                logger.info("库存扣减成功消息处理成功: orderId={}", order.getId());
            } catch (Exception e) {
                logger.error("处理库存扣减成功消息失败: orderId={}, error={}", order.getId(), e.getMessage());
                throw new RuntimeException("处理库存扣减成功消息失败", e);
            }
        };
    }

    /**
     * 处理库存扣减失败消息
     */
    @Bean
    @SentinelResource(value = "inventoryFailedConsumer",
                      fallback = "inventoryFailedFallback",
                      blockHandler = "inventoryFailedBlockHandler")
    public Consumer<Message<Order>> inventoryFailed() {
        return message -> {
            Order order = message.getPayload();
            logger.info("接收到库存扣减失败消息: orderId={}", order.getId());
            
            try {
                // 更新订单状态为失败
                orderService.updateOrderStatus(order.getId(), "FAILED");
                logger.info("库存扣减失败消息处理成功: orderId={}", order.getId());
            } catch (Exception e) {
                logger.error("处理库存扣减失败消息失败: orderId={}, error={}", order.getId(), e.getMessage());
                throw new RuntimeException("处理库存扣减失败消息失败", e);
            }
        };
    }

    // ========== Fallback 和 BlockHandler 方法 ==========

    public void orderDeliveredFallback(Message<Order> message, Throwable e) {
        Order order = message.getPayload();
        logger.warn("订单送达消息处理降级: orderId={}, error={}", order.getId(), e.getMessage());
    }

    public void orderDeliveredBlockHandler(Message<Order> message, BlockException e) {
        Order order = message.getPayload();
        logger.warn("订单送达消息处理被限流: orderId={}, blockType={}", order.getId(), e.getClass().getSimpleName());
    }

    public void inventoryDeductedFallback(Message<Order> message, Throwable e) {
        Order order = message.getPayload();
        logger.warn("库存扣减成功消息处理降级: orderId={}, error={}", order.getId(), e.getMessage());
    }

    public void inventoryDeductedBlockHandler(Message<Order> message, BlockException e) {
        Order order = message.getPayload();
        logger.warn("库存扣减成功消息处理被限流: orderId={}, blockType={}", order.getId(), e.getClass().getSimpleName());
    }

    public void inventoryFailedFallback(Message<Order> message, Throwable e) {
        Order order = message.getPayload();
        logger.warn("库存扣减失败消息处理降级: orderId={}, error={}", order.getId(), e.getMessage());
    }

    public void inventoryFailedBlockHandler(Message<Order> message, BlockException e) {
        Order order = message.getPayload();
        logger.warn("库存扣减失败消息处理被限流: orderId={}, blockType={}", order.getId(), e.getClass().getSimpleName());
    }
}