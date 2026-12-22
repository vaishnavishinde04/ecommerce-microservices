package com.ecommerce.order_service;

import com.ecommerce.order_service.client.*;
import com.ecommerce.order_service.dto.*;
import com.ecommerce.order_service.entity.OrderStatus;
import com.ecommerce.order_service.event.OrderPublisher;
import com.ecommerce.order_service.repository.OrderRepository;
import com.ecommerce.order_service.service.OrderService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.server.ResponseStatusException;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ActiveProfiles("test")
@SpringBootTest
class OrderServiceApplicationTests {

    @Autowired OrderService orders;
    @Autowired OrderRepository rows;
    @MockitoBean ProductClient products;
    @MockitoBean CartClient carts;
    @MockitoBean InventoryClient inventory;
    @MockitoBean OrderPublisher publisher;

    private void setupCart(long owner) {
        when(carts.active(owner)).thenReturn(new Basket(23, 4, List.of(new Basket.Line(5, 2))));
        when(products.current(5)).thenReturn(new Product(5, "Book", new BigDecimal("10.15")));
    }

    @Test
    void commitsOnceAndCancellationRestoresOnce() {
        setupCart(1);
        var order = orders.place(1, "purchase-1");
        assertThat(order.total()).isEqualByComparingTo("20.30");
        assertThat(order.status()).isEqualTo(OrderStatus.PLACED);
        assertThat(orders.place(1, "purchase-1").id()).isEqualTo(order.id());
        verify(inventory).reserve(eq(order.id()), anyList());
        assertThat(rows.findTop50ByEventPendingTrueOrderByIdAsc()).anyMatch(o -> o.id() == order.id());
        assertThatThrownBy(() -> orders.cancel(2, order.id())).isInstanceOf(ResponseStatusException.class);
        orders.cancel(1, order.id());
        assertThat(orders.cancel(1, order.id()).status()).isEqualTo(OrderStatus.CANCELLED);
        verify(inventory).release(order.id());
    }

    @Test
    void insufficientStockKeepsCartActiveAndSuppressesEvent() {
        setupCart(5);
        doThrow(mock(feign.FeignException.Conflict.class)).when(inventory).reserve(anyLong(), anyList());
        assertThatThrownBy(() -> orders.place(5, "purchase-4")).isInstanceOf(ResponseStatusException.class);
        var order = orders.recent(5).getFirst();
        assertThat(order.status()).isEqualTo(OrderStatus.REJECTED);
        verify(carts, never()).checkout(anyLong(), anyLong(), anyLong(), anyLong());
        assertThat(rows.findTop50ByEventPendingTrueOrderByIdAsc()).noneMatch(o -> o.id() == order.id());
    }

    @Test
    void changedCartReleasesReservation() {
        setupCart(3);
        doThrow(mock(feign.FeignException.Conflict.class)).when(carts).checkout(eq(3L), eq(23L), anyLong(), eq(4L));
        assertThatThrownBy(() -> orders.place(3, "purchase-2")).isInstanceOf(ResponseStatusException.class);
        var order = orders.recent(3).getFirst();
        assertThat(order.status()).isEqualTo(OrderStatus.REJECTED);
        verify(inventory).release(order.id());
    }

    @Test
    void ambiguousTimeoutKeepsSnapshotAndResumesSameOrder() {
        setupCart(4);
        doThrow(new IllegalStateException("timeout")).doNothing().when(carts)
                .checkout(eq(4L), eq(23L), anyLong(), eq(4L));
        assertThatThrownBy(() -> orders.place(4, "purchase-3")).isInstanceOf(IllegalStateException.class);
        var pending = orders.recent(4).getFirst();
        assertThat(pending.status()).isEqualTo(OrderStatus.PENDING);
        verify(inventory, never()).release(anyLong());
        assertThat(orders.place(4, "purchase-3").id()).isEqualTo(pending.id());
        verify(carts).active(4);
    }

}
