package com.ecommerce.order_service.client;

import com.ecommerce.order_service.dto.Basket;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "cart-service")
public interface CartClient {
    @GetMapping("/internal/carts/{owner}")
    Basket active(@PathVariable long owner);

    @PutMapping("/internal/carts/{owner}/{cartId}/checkout/{orderId}")
    void checkout(@PathVariable long owner, @PathVariable long cartId,
                  @PathVariable long orderId, @RequestParam long revision);
}
