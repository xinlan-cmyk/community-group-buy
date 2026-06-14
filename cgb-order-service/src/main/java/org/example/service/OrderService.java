package org.example.service;

import org.example.entity.Order;

import java.util.List;

/**
 * 订单服务接口
 */
public interface OrderService {

    /**
     * 查询所有订单
     */
    List<Order> findAll();

    /**
     * 根据ID查询订单
     */
    Order findById(Integer id);

    /**
     * 根据订单编号查询订单
     */
    Order findByOrderNo(String orderId);

    /**
     * 根据用户ID查询订单
     */
    List<Order> findByUserId(Integer userId);

    /**
     * 根据状态查询订单
     */
    List<Order> findByStatus(Integer status);

    /**
     * 根据团长ID查询订单
     */
    List<Order> findByLeaderId(Integer leaderId);

    /**
     * 创建订单
     */
    Order createOrder(Order order);

    /**
     * 更新订单
     */
    int update(Order order);

    /**
     * 更新订单状态
     */
    int updateStatus(Integer id, Integer status);

    /**
     * 根据状态字符串更新订单状态
     */
    void updateOrderStatus(Integer orderId, String status);

    /**
     * 删除订单
     */
    int delete(Integer id);
}