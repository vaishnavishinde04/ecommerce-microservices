package com.ecommerce.order_service;

import com.ecommerce.order_service.entity.*;
import com.ecommerce.order_service.event.OrderPublisher;
import com.ecommerce.order_service.repository.OrderRepository;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import tools.jackson.databind.json.JsonMapper;

class OrderPublisherTests {
    @Test
    @SuppressWarnings("unchecked")
    void onlyAcknowledgedEventsAreMarkedSent() {
        OrderRepository orders = mock(OrderRepository.class);
        KafkaTemplate<String, String> kafka = mock(KafkaTemplate.class);
        PurchaseOrder order = mock(PurchaseOrder.class);
        when(order.id()).thenReturn(8L);
        when(orders.findTop50ByEventPendingTrueOrderByIdAsc()).thenReturn(List.of(order));
        when(kafka.send(eq("order-created"), eq("order-8"), contains("orderId")))
                .thenReturn(CompletableFuture.failedFuture(new IllegalStateException("offline")))
                .thenReturn(CompletableFuture.completedFuture(null));
        var publisher = new OrderPublisher(orders, kafka, JsonMapper.builder().build());
        publisher.publish();
        verify(orders, never()).published(8L);
        publisher.publish();
        verify(orders).published(8L);
    }
}
