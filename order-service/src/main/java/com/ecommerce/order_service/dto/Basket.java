package com.ecommerce.order_service.dto;

import java.util.List;

public record Basket(long cartId, long revision, List<Line> items) {
    public record Line(long productId, int quantity) {}
}
