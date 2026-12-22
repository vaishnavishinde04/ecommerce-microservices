package com.ecommerce.app.event;

import com.ecommerce.app.entity.Order;

public class OrderPlacedEvent {
	private final Order order;

	public OrderPlacedEvent(Order order) {
		this.order = order;
	}

	public Order getOrder() {
		return order;
	}
}
