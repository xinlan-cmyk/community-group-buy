package org.example.entity;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 订单实体类
 */
@Data
public class Order {
    private Integer id;
    private String orderId;           // 订单编号
    private Integer userId;           // 用户ID
    private Integer leaderId;         // 团长ID
private Integer addressId;           // 收货地址ID（自提点ID）
    private Double totalAmount;       // 订单总金额
    private Integer status;           // 订单状态：0-待付款，1-待发货，2-待收货，3-已完成，4-已取消
    private Date createTime;
    private Date updateTime;

    // 订单商品列表
    private List<OrderItem> orderItems;
}