package com.ecommerce.cart_service.controller;

import com.ecommerce.cart_service.dto.CartResponseDTO;
import com.ecommerce.cart_service.service.CartService;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.web.bind.annotation.*;

@Hidden
@RestController
@RequestMapping("/internal/carts/{owner}")
public class CheckoutController {
    private final CartService carts;

    public CheckoutController(CartService carts) {
        this.carts = carts;
    }

    @GetMapping
    public CartResponseDTO active(@PathVariable Long owner) {
        return carts.getCart(owner);
    }

    @PutMapping("/{cartId}/checkout/{orderId}")
    public void checkout(@PathVariable Long owner, @PathVariable Long cartId,
                         @PathVariable Long orderId, @RequestParam long revision) {
        carts.checkout(owner, cartId, revision, orderId);
    }
}
