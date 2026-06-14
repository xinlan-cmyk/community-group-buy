package org.example.mapper;



import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.entity.OrderItem;

import java.util.List;

/**
 * 订单项Mapper
 */
@Mapper
public interface OrderItemMapper {

    /**
     * 根据订单ID查询订单项
     */
    List<OrderItem> findByOrderId(@Param("orderId") Integer orderId);

    /**
     * 批量插入订单项
     */
    int batchInsert(@Param("orderItem") List<OrderItem> orderItems);

    /**
     * 根据订单ID删除订单项
     */
    int deleteByOrderId(@Param("orderId") Integer orderId);
}