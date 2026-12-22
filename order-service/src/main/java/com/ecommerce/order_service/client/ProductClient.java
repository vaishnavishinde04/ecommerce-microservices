package com.ecommerce.order_service.client;

import com.ecommerce.order_service.dto.Product;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "product-service")
public interface ProductClient {
    @GetMapping("/internal/products/{id}")
    Product current(@PathVariable long id);
}
