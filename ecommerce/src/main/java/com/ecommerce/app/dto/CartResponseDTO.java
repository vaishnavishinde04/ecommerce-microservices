package com.ecommerce.app.dto;

import java.time.LocalDateTime;
import java.util.List;

public class CartResponseDTO {

	    private Long id;
	    private Long customerId;
	    private String customerName;
	    private List<CartItemResponseDTO> items;
	    private Double totalAmount;
	    private Integer totalItems;
	    private LocalDateTime createdAt;
		public Long getId() {
			return id;
		}
		public void setId(Long id) {
			this.id = id;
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
		public List<CartItemResponseDTO> getItems() {
			return items;
		}
		public void setItems(List<CartItemResponseDTO> items) {
			this.items = items;
		}
		public Double getTotalAmount() {
			return totalAmount;
		}
		public void setTotalAmount(Double totalAmount) {
			this.totalAmount = totalAmount;
		}
		public Integer getTotalItems() {
			return totalItems;
		}
		public void setTotalItems(Integer totalItems) {
			this.totalItems = totalItems;
		}
		public LocalDateTime getCreatedAt() {
			return createdAt;
		}
		public void setCreatedAt(LocalDateTime createdAt) {
			this.createdAt = createdAt;
		}
	    
	    
	    
}
