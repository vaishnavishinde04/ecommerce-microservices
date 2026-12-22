package com.ecommerce.order_service.service;

import com.ecommerce.order_service.client.*;
import com.ecommerce.order_service.dto.Basket;
import com.ecommerce.order_service.entity.*;
import com.ecommerce.order_service.repository.OrderRepository;
import feign.FeignException;
import org.slf4j.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static com.ecommerce.order_service.entity.OrderStatus.*;
import static org.springframework.http.HttpStatus.*;

@Service
public class OrderProcessor {
    private static final Logger log = LoggerFactory.getLogger(OrderProcessor.class);
    private final OrderRepository orders;
    private final InventoryClient inventory;
    private final CartClient carts;

    public OrderProcessor(OrderRepository orders, InventoryClient inventory, CartClient carts) {
        this.orders = orders;
        this.inventory = inventory;
        this.carts = carts;
    }

    @Transactional
    public void startCancellation(long id, long owner) {
        var order = lock(id);
        if (order.customerId() != owner) throw new ResponseStatusException(NOT_FOUND, "Order not found");
        if (order.status() == CANCELLED || order.status() == CANCELLING) return;
        if (order.status() != PLACED) throw new ResponseStatusException(CONFLICT, "Order cannot be cancelled");
        order.cancel();
    }

    // Serialize retries for this order only. Remote operations are replayable by order ID.
    @Transactional
    public PurchaseOrder process(long id) {
        var order = lock(id);
        switch (order.status()) {
            case PENDING -> checkout(order);
            case RELEASING -> {
                inventory.release(id);
                order.reject();
            }
            case CANCELLING -> {
                inventory.release(id);
                order.cancelled();
            }
            default -> { return order; }
        }
        log.info("Order {} moved to {}", id, order.status());
        return order;
    }

    private void checkout(PurchaseOrder order) {
        var lines = order.items().stream().map(i -> new Basket.Line(i.productId(), i.quantity())).toList();
        try {
            inventory.reserve(order.id(), lines);
        } catch (FeignException.Conflict | FeignException.NotFound unavailable) {
            order.reject();
            return;
        }

        try {
            carts.checkout(order.customerId(), order.cartId(), order.id(), order.revision());
            order.placed();
        } catch (FeignException.Conflict | FeignException.NotFound changed) {
            // Commit this decision before releasing. A timeout alone never proves the cart was unchanged.
            order.releaseStock();
        }
    }

    private PurchaseOrder lock(long id) {
        return orders.findLockedById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Order not found"));
    }
}
