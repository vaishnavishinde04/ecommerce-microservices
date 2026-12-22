package com.ecommerce.app.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.ecommerce.app.entity.OrderStatus;

public class OrderResponseDTO {

    private Long id;
    private Double totalAmount;
    private LocalDateTime createdAt;
    private OrderStatus status;

    private Long customerId;
    private String customerName;

    private List<Long> productIds;


    public OrderResponseDTO() {
		super();
		// TODO Auto-generated constructor stub
	}

	public OrderResponseDTO(Long id, Double totalAmount, LocalDateTime createdAt, OrderStatus status, Long customerId, String customerName, List<Long> productIds) {
        this.id = id;
        this.totalAmount = totalAmount;
        this.createdAt = createdAt;
        this.status = status;
        this.customerId = customerId;
        this.customerName = customerName;
        this.productIds = productIds;
    }

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Double getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(Double totalAmount) {
		this.totalAmount = totalAmount;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public OrderStatus getStatus() {
		return status;
	}

	public void setStatus(OrderStatus status) {
		this.status = status;
	}

	public Long getCustomerId() {
		return customerId;
	}

	public void setCustomerId(Long customerId) {
		this.customerId = customerId;
	}

	public String getCustomerName() {
		return customerName;
	}

	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}

	public List<Long> getProductIds() {
		return productIds;
	}

	public void setProductIds(List<Long> productIds) {
		this.productIds = productIds;
	}
	
	

    
}