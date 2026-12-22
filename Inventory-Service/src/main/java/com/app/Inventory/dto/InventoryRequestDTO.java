package com.app.Inventory.dto;

import jakarta.validation.constraints.*;

public class InventoryRequestDTO {

    @NotNull @Positive
    private Long productId;
    @NotNull @Positive
    private Integer quantity;
    private Integer initialStock;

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
    public Integer getInitialStock() {
        return initialStock;
    }
    public void setInitialStock(Integer initialStock) {
        this.initialStock = initialStock;
    }

}
