package com.ecommerce.order_service.mapper;

import com.ecommerce.order_service.dto.OrderResponse;
import com.ecommerce.order_service.entity.PurchaseOrder;

public final class OrderMapper {
    private OrderMapper() {}

    public static OrderResponse response(PurchaseOrder order) {
        return new OrderResponse(order.id(), order.status(), order.createdAt(), order.items(), order.total());
    }
}
