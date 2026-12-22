package com.ecommerce.app.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import com.ecommerce.app.entity.Product;
import com.ecommerce.app.repository.ProductRepository;

@Service
public class InventoryService {

    private static final Logger log = 
            LoggerFactory.getLogger(InventoryService.class);

    private final ProductRepository productRepository;

    public InventoryService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void reduceStock(Long productId, Integer quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException(
                        "Product not found"));

        if (product.getStock() < quantity) {
            throw new RuntimeException(
                    "Insufficient stock for product: "
                    + product.getName()
                    + ". Available: " + product.getStock());
        }

        product.setStock(product.getStock() - quantity);
        productRepository.save(product);
        log.info("Stock reduced for product: {} by {}",
                 product.getName(), quantity);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void restoreStock(Long productId, Integer quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException(
                        "Product not found"));
        product.setStock(product.getStock() + quantity);
        productRepository.save(product);
        log.info("Stock restored for product: {} by {}",
                 product.getName(), quantity);
    }
}