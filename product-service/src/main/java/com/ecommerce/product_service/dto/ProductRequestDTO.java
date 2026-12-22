package com.ecommerce.product_service.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class ProductRequestDTO {
    @NotBlank @Size(max = 255)
    private String name;
    @Size(max = 255)
    private String description;
    @NotNull @Positive @Digits(integer = 10, fraction = 2)
    private BigDecimal price;
    @NotNull @Positive
    private Long categoryId;
    @NotNull @PositiveOrZero
    private Integer initialStock;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public Integer getInitialStock() {
        return initialStock;
    }

    public void setInitialStock(Integer initialStock) {
        this.initialStock = initialStock;
    }

}
