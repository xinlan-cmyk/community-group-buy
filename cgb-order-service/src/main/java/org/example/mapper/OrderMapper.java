package org.example.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.entity.Order;

import java.util.List;

/**
 * 订单Mapper
 */
@Mapper
public interface OrderMapper {

    /**
     * 查询所有订单
     */
    List<Order> findAll();

    /**
     * 根据ID查询订单
     */
    Order findById(@Param("id") Integer id);

    /**
     * 根据订单编号查询订单
     */
    Order findByOrderNo(@Param("orderId") String orderNo);

    /**
     * 根据用户ID查询订单
     */
    List<Order> findByUserId(@Param("userId") Integer userId);

    /**
     * 根据状态查询订单
     */
    List<Order> findByStatus(@Param("status") Integer status);

    /**
     * 根据团长ID查询订单
     */
    List<Order> findByLeaderId(@Param("leaderId") Integer leaderId);

    /**
     * 新增订单
     */
    int insert(Order order);

    /**
     * 更新订单
     */
    int update(Order order);

    /**
     * 更新订单状态
     */
    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    /**
     * 删除订单
     */
    int delete(@Param("id") Integer id);
}