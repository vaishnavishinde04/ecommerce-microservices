package com.ecommerce.order_service.client;

import com.ecommerce.order_service.dto.Basket;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "inventory-service")
public interface InventoryClient {
    @PutMapping("/internal/reservations/{orderId}")
    void reserve(@PathVariable long orderId, @RequestBody List<Basket.Line> items);

    @DeleteMapping("/internal/reservations/{orderId}")
    void release(@PathVariable long orderId);
}
