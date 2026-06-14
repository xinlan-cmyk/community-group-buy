package org.example.service.impl;

import org.example.entity.Cart;
import org.example.mapper.CartMapper;
import org.example.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 购物车服务实现类
 */
@Service
public class CartServiceImpl implements CartService {

    @Autowired
    private CartMapper cartMapper;

    @Override
    public List<Cart> getCartByUserId(Integer userId) {
        return cartMapper.findByUserId(userId);
    }

    @Override
    @Transactional
    public int addToCart(Cart cart) {
        // 检查是否已存在该商品
        Cart existing = cartMapper.findByUserIdAndProductId(cart.getUserId(), cart.getProductId());
        if (existing != null) {
            // 累加数量
            int newQuantity = existing.getQuantity() + cart.getQuantity();
            // 检查是否超过库存
            if (newQuantity > cart.getStock()) {
                newQuantity = cart.getStock();
            }
            return cartMapper.updateQuantity(existing.getId(), newQuantity);
        } else {
            // 新增购物车项
            return cartMapper.insert(cart);
        }
    }

    @Override
    @Transactional
    public int updateQuantity(Integer id, Integer quantity) {
        return cartMapper.updateQuantity(id, quantity);
    }

    @Override
    @Transactional
    public int removeFromCart(Integer id) {
        return cartMapper.delete(id);
    }

    @Override
    @Transactional
    public int clearCart(Integer userId) {
        return cartMapper.deleteByUserId(userId);
    }
}