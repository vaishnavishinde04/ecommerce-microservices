package com.ecommerce.cart_service.dto;

import java.math.BigDecimal;
import java.util.List;

public class CartResponseDTO {
    private Long cartId;
    private long revision;
    public long getRevision() { return revision; }
    public void setRevision(long revision) { this.revision = revision; }
    private Long customerId;
    private List<CartItemDTO> items;
    private BigDecimal totalAmount;
    private String status;

    public Long getCartId() {
        return cartId;
    }

    public void setCartId(Long cartId) {
        this.cartId = cartId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public List<CartItemDTO> getItems() {
        return items;
    }

    public void setItems(List<CartItemDTO> items) {
        this.items = items;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
