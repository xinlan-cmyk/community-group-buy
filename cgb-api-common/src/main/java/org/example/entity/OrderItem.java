package org.example.entity;

import lombok.Data;

/**
 * 订单项实体类
 */
@Data
public class OrderItem {
    private Integer id;
    private Integer orderId;      // 订单ID
    private Integer productId;    // 商品ID
    private String productName;   // 商品名称
    private Double productPrice;         // 商品单价
    private Integer quantity;     // 购买数量
}