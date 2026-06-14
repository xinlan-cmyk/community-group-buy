package org.example.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import org.example.config.SentinelConfig;
import org.example.entity.Order;
import org.example.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 订单控制器
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * 查询所有订单
     */
    @GetMapping
    public ResponseEntity<List<Order>> findAll() {
        return ResponseEntity.ok(orderService.findAll());
    }

    /**
     * 根据ID查询订单
     */
    @GetMapping("/{id}")
    public ResponseEntity<Order> findById(@PathVariable Integer id) {
        Order order = orderService.findById(id);
        if (order == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(order);
    }

    /**
     * 根据订单编号查询订单
     */
    @GetMapping("/orderId/{orderId}")
    public ResponseEntity<Order> findByOrderNo(@PathVariable String orderId) {
        Order order = orderService.findByOrderNo(orderId);
        if (order == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(order);
    }

    /**
     * 根据用户ID查询订单
     */
    @GetMapping("/user/{userId}")
    @SentinelResource(value = "findByUserId", 
                      fallback = "findByUserIdFallback", 
                      blockHandler = "findByUserIdBlockHandler")
    public ResponseEntity<List<Order>> findByUserId(@PathVariable Integer userId) {
        return ResponseEntity.ok(orderService.findByUserId(userId));
    }

    /**
     * 查询订单降级处理
     */
    public ResponseEntity<String> findByUserIdFallback(Integer userId, Throwable e) {
        return ResponseEntity.ok(SentinelConfig.fallbackHandler("findByUserId", e));
    }

    /**
     * 查询订单限流处理
     */
    public ResponseEntity<String> findByUserIdBlockHandler(Integer userId, BlockException e) {
        return ResponseEntity.status(429).body(SentinelConfig.blockHandler("findByUserId", e));
    }

    /**
     * 根据状态查询订单
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Order>> findByStatus(@PathVariable Integer status) {
        return ResponseEntity.ok(orderService.findByStatus(status));
    }

    /**
     * 根据团长ID查询订单
     */
    @GetMapping("/leader/{leaderId}")
    public ResponseEntity<List<Order>> findByLeaderId(@PathVariable Integer leaderId) {
        return ResponseEntity.ok(orderService.findByLeaderId(leaderId));
    }

    /**
     * 创建订单
     */
    @PostMapping
    @SentinelResource(value = "createOrder", 
                      fallback = "createOrderFallback", 
                      blockHandler = "createOrderBlockHandler")
    public ResponseEntity<Order> createOrder(@RequestBody Order order) {
        Order createdOrder = orderService.createOrder(order);
        return ResponseEntity.ok(createdOrder);
    }

    /**
     * 创建订单降级处理
     */
    public ResponseEntity<String> createOrderFallback(Order order, Throwable e) {
        return ResponseEntity.ok(SentinelConfig.fallbackHandler("createOrder", e));
    }

    /**
     * 创建订单限流处理
     */
    public ResponseEntity<String> createOrderBlockHandler(Order order, BlockException e) {
        return ResponseEntity.status(429).body(SentinelConfig.blockHandler("createOrder", e));
    }

    /**
     * 更新订单
     */
    @PutMapping("/{id}")
    public ResponseEntity<Integer> update(@PathVariable Integer id, @RequestBody Order order) {
        order.setId(id);
        int result = orderService.update(order);
        return ResponseEntity.ok(result);
    }

    /**
     * 更新订单状态
     */
    @PutMapping("/{id}/status/{status}")
    public ResponseEntity<Integer> updateStatus(@PathVariable Integer id, @PathVariable Integer status) {
        int result = orderService.updateStatus(id, status);
        return ResponseEntity.ok(result);
    }

    /**
     * 删除订单
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Integer> delete(@PathVariable Integer id) {
        int result = orderService.delete(id);
        return ResponseEntity.ok(result);
    }
}