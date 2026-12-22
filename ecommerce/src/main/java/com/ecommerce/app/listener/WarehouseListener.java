package com.ecommerce.app.listener;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.ecommerce.app.event.OrderPlacedEvent;

@Component
public class WarehouseListener {

	@EventListener
	public void notifyWarehouse(OrderPlacedEvent event) {
		
		System.out.println("Warehouse notified");
	}
}
