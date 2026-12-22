package com.ecommerce.order_service.controller;

import com.ecommerce.order_service.dto.OrderResponse;
import com.ecommerce.order_service.service.OrderService;
import jakarta.validation.constraints.Pattern;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
public class OrderController {
    private final OrderService orders;

    public OrderController(OrderService orders) {
        this.orders = orders;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse place(Principal user,
            @RequestHeader("Idempotency-Key") @Pattern(regexp = "[a-z0-9-]{8,64}") String key) {
        return orders.place(Long.parseLong(user.getName()), key);
    }

    @GetMapping
    public List<OrderResponse> recent(Principal user) {
        return orders.recent(Long.parseLong(user.getName()));
    }

    @GetMapping("/{id}")
    public OrderResponse get(Principal user, @PathVariable long id) {
        return orders.get(Long.parseLong(user.getName()), id);
    }

    @PostMapping("/{id}/cancel")
    public OrderResponse cancel(Principal user, @PathVariable long id) {
        return orders.cancel(Long.parseLong(user.getName()), id);
    }
}
