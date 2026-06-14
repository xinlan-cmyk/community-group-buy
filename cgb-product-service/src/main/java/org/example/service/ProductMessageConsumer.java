package org.example.service;

import com.alibaba.csp.sentinel.annotation.SentinelResource;

import org.example.entity.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.context.annotation.Bean;

import org.springframework.messaging.Message;
import org.springframework.stereotype.Service;

import java.util.function.Consumer;

/**
 * 商品服务消息消费者
 */
@Service
public class ProductMessageConsumer {

    private static final Logger logger = LoggerFactory.getLogger(ProductMessageConsumer.class);

    @Autowired
    private ProductService productService;

    @Autowired
    private StreamBridge streamBridge;

    /**
     * 处理订单创建消息，扣减库存
     */
    @Bean
    @SentinelResource(value = "orderCreatedConsumer")
    public Consumer<Message<Order>> orderCreated() {
        return message -> {
            Order order = message.getPayload();
            logger.info("商品服务接收到订单创建消息: orderId={}", order.getOrderId());

            try {
                // 扣减库存
                boolean success = productService.decreaseStockForOrder(order);

                if (success) {
                    // 发送库存扣减成功消息
                    streamBridge.send("inventoryDeducted-out-0", order);
                    logger.info("库存扣减成功: orderId={}", order.getOrderId());
                } else {
                    // 发送库存扣减失败消息
                    streamBridge.send("inventoryFailed-out-0", order);
                    logger.warn("库存扣减失败: orderId={}", order.getOrderId());
                }
            } catch (Exception e) {
                logger.error("处理订单创建消息失败: orderId={}, error={}", order.getOrderId(), e.getMessage());
                streamBridge.send("inventoryFailed-out-0", order);
            }
        };
    }

    /**
     * 处理订单取消消息，恢复库存
     */
    @Bean
    @SentinelResource(value = "orderCancelledConsumer")
    public Consumer<Message<Order>> orderCancelled() {
        return message -> {
            Order order = message.getPayload();
            logger.info("商品服务接收到订单取消消息: orderId={}", order.getOrderId());

            try {
                // 恢复库存
                productService.restoreStockForOrder(order);
                logger.info("库存恢复成功: orderId={}", order.getOrderId());
            } catch (Exception e) {
                logger.error("处理订单取消消息失败: orderId={}, error={}", order.getOrderId(), e.getMessage());
            }
        };
    }
}