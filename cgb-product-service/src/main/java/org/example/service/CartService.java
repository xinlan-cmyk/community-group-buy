package org.example.service;

import org.example.entity.Cart;

import java.util.List;

/**
 * 购物车服务接口
 */
public interface CartService {

    /**
     * 获取用户购物车所有商品
     */
    List<Cart> getCartByUserId(Integer userId);

    /**
     * 添加商品到购物车
     */
    int addToCart(Cart cart);

    /**
     * 更新购物车商品数量
     */
    int updateQuantity(Integer id, Integer quantity);

    /**
     * 删除购物车商品
     */
    int removeFromCart(Integer id);

    /**
     * 清空用户购物车
     */
    int clearCart(Integer userId);
}