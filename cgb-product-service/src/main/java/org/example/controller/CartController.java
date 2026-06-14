package org.example.controller;

import org.example.entity.Cart;
import org.example.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 购物车控制器
 */
@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    /**
     * 获取用户购物车所有商品
     */
    @GetMapping("/{userId}")
    public ResponseEntity<List<Cart>> getCart(@PathVariable Integer userId) {
        return ResponseEntity.ok(cartService.getCartByUserId(userId));
    }

    /**
     * 添加商品到购物车
     */
    @PostMapping
    public ResponseEntity<Integer> addToCart(@RequestBody Cart cart) {
        int result = cartService.addToCart(cart);
        return ResponseEntity.ok(result);
    }

    /**
     * 更新购物车商品数量
     */
    @PutMapping("/{id}")
    public ResponseEntity<Integer> updateQuantity(
            @PathVariable Integer id,
            @RequestParam Integer quantity) {
        int result = cartService.updateQuantity(id, quantity);
        return ResponseEntity.ok(result);
    }

    /**
     * 删除购物车商品
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Integer> removeFromCart(@PathVariable Integer id) {
        int result = cartService.removeFromCart(id);
        return ResponseEntity.ok(result);
    }

    /**
     * 清空用户购物车
     */
    @DeleteMapping("/user/{userId}")
    public ResponseEntity<Integer> clearCart(@PathVariable Integer userId) {
        int result = cartService.clearCart(userId);
        return ResponseEntity.ok(result);
    }
}