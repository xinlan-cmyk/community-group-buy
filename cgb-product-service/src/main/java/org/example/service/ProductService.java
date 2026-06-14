package org.example.service;

import org.example.entity.Order;
import org.example.entity.Product;

import java.util.List;

/**
 * 商品服务接口
 */
public interface ProductService {

    List<Product> findAll();

    Product findById(Integer id);

    List<Product> findByStatus(Integer status);

    int insert(Product product);

    int update(Product product);

    int delete(Integer id);

    int decreaseStock(Integer id, Integer quantity);

    int increaseStock(Integer id, Integer quantity);

    /**
     * 为订单扣减库存
     */
    boolean decreaseStockForOrder(Order order);

    /**
     * 为订单恢复库存
     */
    void restoreStockForOrder(Order order);
}