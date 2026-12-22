package com.ecommerce.cart_service.service;

import com.ecommerce.cart_service.client.ProductClient;
import com.ecommerce.cart_service.dto.*;
import com.ecommerce.cart_service.entity.*;
import com.ecommerce.cart_service.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static com.ecommerce.cart_service.mapper.CartMapper.mapToDTO;
import static org.springframework.http.HttpStatus.*;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductClient productClient;

    public CartService(CartRepository cartRepository,
                       CartItemRepository cartItemRepository,
                       ProductClient productClient) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productClient = productClient;
    }

    @Transactional
    public CartResponseDTO addToCart(Long customerId, AddToCartDTO request) {
        // Get product details from Product Service
        ProductResponseDTO product = productClient.getProduct(request.getProductId());

        // Find existing active cart or create new one
        Cart cart = cartRepository
                .findByCustomerIdAndStatus(customerId, CartStatus.ACTIVE)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setCustomerId(customerId);
                    return cartRepository.save(newCart);
                });

        // Check if product already in cart
        CartItem existingItem = cart.getItems().stream()
                .filter(item -> item.getProductId().equals(request.getProductId()))
                .findFirst().orElse(null);

        if (existingItem != null) {
            // Update quantity if already exists
            if (existingItem.getQuantity() + request.getQuantity() > 1000) {
                throw new ResponseStatusException(CONFLICT, "Maximum quantity is 1000");
            }
            existingItem.setQuantity(existingItem.getQuantity() + request.getQuantity());
            cartItemRepository.save(existingItem);
        } else {
            // Add new item
            CartItem newItem = new CartItem();
            newItem.setProductId(product.getId());
            newItem.setProductName(product.getName());
            newItem.setProductPrice(product.getPrice());
            newItem.setQuantity(request.getQuantity());
            newItem.setCart(cart);
            cart.getItems().add(newItem);
        }

        cart.changed();
        return mapToDTO(cartRepository.save(cart));
    }

    @Transactional
    public CartResponseDTO getCart(Long customerId) {
        Cart cart = cartRepository
                .findByCustomerIdAndStatus(customerId, CartStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "No active cart found"));
        return mapToDTO(cart);
    }

    @Transactional
    public void removeFromCart(Long customerId, Long cartId, Long productId) {
        Cart cart = owned(customerId, cartId);
        if (cart.getStatus() != CartStatus.ACTIVE ||
                !cart.getItems().removeIf(item -> item.getProductId().equals(productId))) {
            throw new ResponseStatusException(NOT_FOUND, "Active cart item not found");
        }
        cart.changed();
    }

    @Transactional
    public void checkout(Long customerId, Long cartId, long revision, Long orderId) {
        Cart cart = owned(customerId, cartId);
        if (orderId.equals(cart.getCheckoutOrder())) return;
        if (cart.getStatus() != CartStatus.ACTIVE || cart.getRevision() != revision) {
            throw new ResponseStatusException(CONFLICT, "Cart changed during checkout");
        }
        cart.checkout(orderId);
    }

    private Cart owned(Long customerId, Long cartId) {
        return cartRepository.findByIdAndCustomerId(cartId, customerId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Cart not found"));
    }
}
