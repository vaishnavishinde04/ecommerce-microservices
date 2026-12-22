package com.ecommerce.app.dto;

import java.util.List;

import com.ecommerce.app.entity.ProductStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

public class ProductRequestDTO {

    @NotBlank(message = "Product name is required")
    private String name;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be positive")
    private Double price;

    @NotNull(message = "Stock is required")
    @Min(value = 0, message = "Stock cannot be negative")
    private Integer stock;

    private String description;

    private ProductStatus status;
    
    private List<Long> categoryIds;

	public List<Long> getCategoryIds() {
		return categoryIds;
	}

	public void setCategoryIds(List<Long> categoryIds) {
		this.categoryIds = categoryIds;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Double getPrice() {
		return price;
	}

	public void setPrice(Double price) {
		this.price = price;
	}

	public Integer getStock() {
		return stock;
	}

	public void setStock(Integer stock) {
		this.stock = stock;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public ProductStatus getStatus() {
		return status;
	}

	public void setStatus(ProductStatus status) {
		this.status = status;
	}

	public ProductRequestDTO(@NotBlank(message = "Product name is required") String name,
			@NotNull(message = "Price is required") @Positive(message = "Price must be positive") Double price,
			@NotNull(message = "Stock is required") @Min(value = 0, message = "Stock cannot be negative") Integer stock,
			String description, ProductStatus status) {
		super();
		this.name = name;
		this.price = price;
		this.stock = stock;
		this.description = description;
		this.status = status;
	}

	public ProductRequestDTO() {
		super();
		// TODO Auto-generated constructor stub
	}
    
    

}