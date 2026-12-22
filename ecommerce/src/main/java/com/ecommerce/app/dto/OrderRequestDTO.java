package com.ecommerce.app.dto;

import java.util.List;

import com.ecommerce.app.entity.OrderStatus;

public class OrderRequestDTO {

    private Long customerId;
    private List<Long> productIds;
    private OrderStatus status;
    private List<OrderItemRequestDTO> items;
    
    public OrderRequestDTO() {
    }

	public OrderRequestDTO(Long customerId, List<Long> productIds, OrderStatus status,
			List<OrderItemRequestDTO> items) {
		super();
		this.customerId = customerId;
		this.productIds = productIds;
		this.status = status;
		this.items = items;
	}

	public Long getCustomerId() {
		return customerId;
	}

	public void setCustomerId(Long customerId) {
		this.customerId = customerId;
	}

	public List<Long> getProductIds() {
		return productIds;
	}

	public void setProductIds(List<Long> productIds) {
		this.productIds = productIds;
	}

	public OrderStatus getStatus() {
		return status;
	}

	public void setStatus(OrderStatus status) {
		this.status = status;
	}

	public List<OrderItemRequestDTO> getItems() {
		return items;
	}

	public void setItems(List<OrderItemRequestDTO> items) {
		this.items = items;
	}

    
}