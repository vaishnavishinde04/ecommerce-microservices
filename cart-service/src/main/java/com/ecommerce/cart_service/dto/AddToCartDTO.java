package com.ecommerce.cart_service.dto;

import jakarta.validation.constraints.*;

public class AddToCartDTO {

    private Long customerId;
    @NotNull @Positive
    private Long productId;
    @NotNull @Positive @Max(1000)
    private Integer quantity;

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
