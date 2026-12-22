package com.app.Inventory.dto;

import jakarta.validation.constraints.*;

public class InventorySetupDTO {
    @NotNull @Positive
    private Long productId;
    @NotNull @PositiveOrZero
    private Integer initialStock;

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public Integer getInitialStock() { return initialStock; }
    public void setInitialStock(Integer initialStock) { this.initialStock = initialStock; }
}
