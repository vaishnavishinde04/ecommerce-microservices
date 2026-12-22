package com.ecommerce.product_service.controller;

import com.ecommerce.product_service.dto.ProductResponseDTO;
import com.ecommerce.product_service.service.ProductService;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.web.bind.annotation.*;

@Hidden
@RestController
public class CheckoutProductController {
    private final ProductService products;

    public CheckoutProductController(ProductService products) {
        this.products = products;
    }

    @GetMapping("/internal/products/{id}")
    public ProductResponseDTO current(@PathVariable Long id) {
        return products.currentPrice(id);
    }
}
