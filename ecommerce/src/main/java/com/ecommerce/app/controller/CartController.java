package com.ecommerce.app.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ecommerce.app.dto.CartItemRequestDTO;
import com.ecommerce.app.dto.CartResponseDTO;
import com.ecommerce.app.service.CartService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping("/{customerId}")
    public ResponseEntity<CartResponseDTO> getCart(
            @PathVariable Long customerId) {
        return ResponseEntity.ok(cartService.getCart(customerId));
    }

    @PostMapping("/{customerId}/items")
    public ResponseEntity<CartResponseDTO> addItem(
            @PathVariable Long customerId,
            @Valid @RequestBody CartItemRequestDTO request) {
        return ResponseEntity.ok(cartService.addItem(customerId, request));
    }

    @PatchMapping("/{customerId}/items/{itemId}")
    public ResponseEntity<CartResponseDTO> updateQuantity(
            @PathVariable Long customerId,
            @PathVariable Long itemId,
            @RequestParam Integer quantity) {
        return ResponseEntity.ok(
            cartService.updateItemQuantity(customerId, itemId, quantity));
    }

    @DeleteMapping("/{customerId}/items/{itemId}")
    public ResponseEntity<CartResponseDTO> removeItem(
            @PathVariable Long customerId,
            @PathVariable Long itemId) {
        return ResponseEntity.ok(cartService.removeItem(customerId, itemId));
    }

    @DeleteMapping("/{customerId}")
    public ResponseEntity<String> clearCart(
            @PathVariable Long customerId) {
        cartService.clearCart(customerId);
        return ResponseEntity.ok("Cart cleared successfully");
    }
}