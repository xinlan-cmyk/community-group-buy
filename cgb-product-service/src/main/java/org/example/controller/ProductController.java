package org.example.controller;

import org.example.entity.Product;
import org.example.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品控制器
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    /**
     * 查询所有商品
     */
    @GetMapping
    public ResponseEntity<List<Product>> findAll() {
        return ResponseEntity.ok(productService.findAll());
    }

    /**
     * 根据ID查询商品
     */
    @GetMapping("/{id}")
    public ResponseEntity<Product> findById(@PathVariable Integer id) {
        Product product = productService.findById(id);
        if (product == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(product);
    }

    /**
     * 根据状态查询商品
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Product>> findByStatus(@PathVariable Integer status) {
        return ResponseEntity.ok(productService.findByStatus(status));
    }

    /**
     * 新增商品
     */
    @PostMapping
    public ResponseEntity<Integer> insert(@RequestBody Product product) {
        int result = productService.insert(product);
        return ResponseEntity.ok(result);
    }

    /**
     * 更新商品
     */
    @PutMapping("/{id}")
    public ResponseEntity<Integer> update(@PathVariable Integer id, @RequestBody Product product) {
        product.setId(id);
        int result = productService.update(product);
        return ResponseEntity.ok(result);
    }

    /**
     * 删除商品
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Integer> delete(@PathVariable Integer id) {
        int result = productService.delete(id);
        return ResponseEntity.ok(result);
    }

    /**
     * 扣减库存
     */
    @PostMapping("/{id}/stock/decrease")
    public ResponseEntity<Integer> decreaseStock(@PathVariable Integer id, @RequestParam Integer quantity) {
        int result = productService.decreaseStock(id, quantity);
        return ResponseEntity.ok(result);
    }
}