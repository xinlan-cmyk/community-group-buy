package org.example.feign;

import org.example.entity.Product;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 商品服务Feign客户端
 */
@FeignClient(name = "cgb-product-service")
public interface ProductFeignClient {

    /**
     * 查询所有商品
     */
    @GetMapping("/api/products")
    List<Product> findAll();

    /**
     * 根据ID查询商品
     */
    @GetMapping("/api/products/{id}")
    Product findById(@PathVariable("id") Integer id);

    /**
     * 扣减库存
     */
    @PostMapping("/api/products/{id}/stock/decrease")
    Integer decreaseStock(@PathVariable("id") Integer id, @RequestParam("quantity") Integer quantity);
}