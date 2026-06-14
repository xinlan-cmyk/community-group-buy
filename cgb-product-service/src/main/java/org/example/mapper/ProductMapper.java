package org.example.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.entity.Product;

import java.util.List;

/**
 * 商品Mapper
 */
@Mapper
public interface ProductMapper {
    
    /**
     * 查询所有商品
     */
    List<Product> findAll();
    
    /**
     * 根据ID查询商品
     */
    Product findById(@Param("id") Integer id);
    
    /**
     * 根据状态查询商品
     */
    List<Product> findByStatus(@Param("status") Integer status);
    
    /**
     * 新增商品
     */
    int insert(Product product);
    
    /**
     * 更新商品
     */
    int update(Product product);
    
    /**
     * 删除商品
     */
    int delete(@Param("id") Integer id);
    
    /**
     * 扣减库存
     */
    int decreaseStock(@Param("id") Integer id, @Param("quantity") Integer quantity);

    /**
     * 增加库存
     */
    int increaseStock(@Param("id") Integer id, @Param("quantity") Integer quantity);
}
