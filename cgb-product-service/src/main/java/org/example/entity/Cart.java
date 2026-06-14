package org.example.entity;

import lombok.Data;

/**
 * 购物车项实体类
 */
@Data
public class Cart {
    private Integer id;
    private Integer userId;        // 用户ID
    private Integer productId;     // 商品ID
    private String productTitle;   // 商品名称
    private Double productPrice;   // 商品单价
    private String productImage;   // 商品图片
    private String unit;           // 商品单位
    private Integer quantity;      // 购买数量
    private Integer stock;         // 库存上限
}