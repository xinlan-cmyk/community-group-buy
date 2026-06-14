package org.example.service.impl;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import org.example.entity.Order;
import org.example.entity.OrderItem;
import org.example.entity.Product;
import org.example.mapper.ProductMapper;
import org.example.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 商品服务实现
 */
@Service
public class ProductServiceImpl implements ProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductServiceImpl.class);

    @Autowired
    private ProductMapper productMapper;

    @Override
    public List<Product> findAll() {
        return productMapper.findAll();
    }

    @Override
    @SentinelResource(value = "findProductById", fallback = "findProductByIdFallback")
    public Product findById(Integer id) {
        return productMapper.findById(id);
    }

    @Override
    public List<Product> findByStatus(Integer status) {
        return productMapper.findByStatus(status);
    }

    @Override
    public int insert(Product product) {
        return productMapper.insert(product);
    }

    @Override
    public int update(Product product) {
        return productMapper.update(product);
    }

    @Override
    public int delete(Integer id) {
        return productMapper.delete(id);
    }

    @Override
    @SentinelResource(value = "decreaseStock", fallback = "decreaseStockFallback")
    @Transactional
    public int decreaseStock(Integer id, Integer quantity) {
        Product product = productMapper.findById(id);
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }
        if (product.getStock() < quantity) {
            throw new RuntimeException("库存不足");
        }
        return productMapper.decreaseStock(id, quantity);
    }

    @Override
    @Transactional
    public int increaseStock(Integer id, Integer quantity) {
        return productMapper.increaseStock(id, quantity);
    }

    @Override
    @Transactional
    public boolean decreaseStockForOrder(Order order) {
        try {
            for (OrderItem item : order.getOrderItems()) {
                Product product = productMapper.findById(item.getProductId());
                if (product == null || product.getStock() < item.getQuantity()) {
                    logger.warn("库存不足: productId={}, required={}, available={}",
                            item.getProductId(), item.getQuantity(),
                            product != null ? product.getStock() : 0);
                    return false;
                }
                productMapper.decreaseStock(item.getProductId(), item.getQuantity());
            }
            return true;
        } catch (Exception e) {
            logger.error("扣减库存失败: orderId={}, error={}", order.getOrderId(), e.getMessage());
            return false;
        }
    }

    @Override
    @Transactional
    public void restoreStockForOrder(Order order) {
        try {
            for (OrderItem item : order.getOrderItems()) {
                productMapper.increaseStock(item.getProductId(), item.getQuantity());
            }
        } catch (Exception e) {
            logger.error("恢复库存失败: orderId={}, error={}", order.getOrderId(), e.getMessage());
        }
    }

    // Fallback 方法
    public Product findProductByIdFallback(Integer id, Throwable e) {
        logger.warn("查询商品降级处理: id={}, error={}", id, e.getMessage());
        return null;
    }

    public int decreaseStockFallback(Integer id, Integer quantity, Throwable e) {
        logger.warn("扣减库存降级处理: id={}, quantity={}, error={}", id, quantity, e.getMessage());
        throw new RuntimeException("库存服务暂时不可用");
    }
}