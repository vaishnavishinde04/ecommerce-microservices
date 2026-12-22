package com.ecommerce.cart_service.controller;

import com.ecommerce.cart_service.dto.*;
import com.ecommerce.cart_service.service.CartService;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping("/add")
    public CartResponseDTO addToCart(Principal user, @Valid @RequestBody AddToCartDTO request) {
        Long owner = Long.valueOf(user.getName());
        if (request.getCustomerId() != null && !owner.equals(request.getCustomerId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Customer mismatch");
        }
        return cartService.addToCart(owner, request);
    }

    @GetMapping("/{customerId}")
    public CartResponseDTO getCart(Principal user, @PathVariable Long customerId) {
        if (!user.getName().equals(customerId.toString())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Customer mismatch");
        }
        return cartService.getCart(customerId);
    }

    @DeleteMapping("/{cartId}/item/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeFromCart(Principal user, @PathVariable Long cartId, @PathVariable Long productId) {
        cartService.removeFromCart(Long.valueOf(user.getName()), cartId, productId);
    }
}
