package org.example.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.entity.Cart;

import java.util.List;

/**
 * 购物车Mapper
 */
@Mapper
public interface CartMapper {

    /**
     * 根据用户ID查询购物车所有商品
     */
    List<Cart> findByUserId(@Param("userId") Integer userId);

    /**
     * 根据用户ID和商品ID查询购物车项
     */
    Cart findByUserIdAndProductId(@Param("userId") Integer userId, @Param("productId") Integer productId);

    /**
     * 添加商品到购物车
     */
    int insert(Cart cart);

    /**
     * 更新购物车商品数量
     */
    int updateQuantity(@Param("id") Integer id, @Param("quantity") Integer quantity);

    /**
     * 删除购物车商品
     */
    int delete(@Param("id") Integer id);

    /**
     * 清空用户购物车
     */
    int deleteByUserId(@Param("userId") Integer userId);
}