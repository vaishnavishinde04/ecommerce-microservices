package com.ecommerce.order_service.service;

import com.ecommerce.order_service.client.*;
import com.ecommerce.order_service.dto.*;
import com.ecommerce.order_service.entity.*;
import com.ecommerce.order_service.mapper.OrderMapper;
import com.ecommerce.order_service.repository.OrderRepository;
import java.util.List;
import org.slf4j.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import static com.ecommerce.order_service.entity.OrderStatus.*;
import static org.springframework.http.HttpStatus.*;

@Service
public class OrderService {
    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private final OrderRepository orders;
    private final OrderProcessor processor;
    private final CartClient carts;
    private final ProductClient products;

    public OrderService(OrderRepository orders, OrderProcessor processor, CartClient carts, ProductClient products) {
        this.orders = orders;
        this.processor = processor;
        this.carts = carts;
        this.products = products;
    }

    public OrderResponse place(long owner, String key) {
        var order = orders.findByCustomerIdAndRequestKey(owner, key).orElseGet(() -> create(owner, key));
        var result = processor.process(order.id());
        if (result.status() == RELEASING) result = processor.process(order.id());
        if (result.status() == REJECTED) {
            throw new ResponseStatusException(CONFLICT, "Stock unavailable or cart changed. Review cart before retrying.");
        }
        return OrderMapper.response(result);
    }

    private PurchaseOrder create(long owner, String key) {
        Basket cart = carts.active(owner);
        if (cart.items().isEmpty()) throw new ResponseStatusException(CONFLICT, "Cart is empty");
        var items = cart.items().stream().map(line -> {
            Product product = products.current(line.productId());
            return new OrderItem(product.id(), product.name(), line.quantity(), product.price());
        }).toList();
        // Repository transaction commits the snapshot before the first stock mutation.
        return orders.save(new PurchaseOrder(owner, key, cart.cartId(), cart.revision(), items));
    }

    public OrderResponse cancel(long owner, long id) {
        processor.startCancellation(id, owner);
        return OrderMapper.response(processor.process(id));
    }

    public OrderResponse get(long owner, long id) {
        return orders.findByIdAndCustomerId(id, owner).map(OrderMapper::response)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Order not found"));
    }

    public List<OrderResponse> recent(long owner) {
        return orders.findTop50ByCustomerIdOrderByIdDesc(owner).stream().map(OrderMapper::response).toList();
    }

    @Scheduled(fixedDelayString = "${orders.retry-ms:30000}")
    public void retryUnfinished() {
        for (Long id : orders.unfinished(List.of(PENDING, RELEASING, CANCELLING))) {
            try {
                processor.process(id);
            } catch (RuntimeException ex) {
                log.warn("Order {} remains unfinished ({})", id, ex.getClass().getSimpleName());
            }
        }
    }
}
