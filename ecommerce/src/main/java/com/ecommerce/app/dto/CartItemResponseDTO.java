package com.ecommerce.app.dto;

public class CartItemResponseDTO {

	private Long id;
	private Long productId;
	private Double subTotal;
	private Integer quantity;
	private String productName;
	private Double price;
	
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public Long getProductId() {
		return productId;
	}
	public void setProductId(Long productId) {
		this.productId = productId;
	}
	public Double getSubTotal() {
		return subTotal;
	}
	public void setSubTotal(Double subTotal) {
		this.subTotal = subTotal;
	}
	public Integer getQuantity() {
		return quantity;
	}
	public void setQuantity(Integer quantity) {
		this.quantity = quantity;
	}
	public String getProductName() {
		return productName;
	}
	public void setProductName(String productName) {
		this.productName = productName;
	}
	public Double getPrice() {
		return price;
	}
	public void setPrice(Double price) {
		this.price = price;
	}
	public CartItemResponseDTO(Long id, Long productId, Double subTotal, Integer quantity, String productName,
			Double price) {
		super();
		this.id = id;
		this.productId = productId;
		this.subTotal = subTotal;
		this.quantity = quantity;
		this.productName = productName;
		this.price = price;
	}
	public CartItemResponseDTO() {
		super();
		// TODO Auto-generated constructor stub
	}
	
	
}
