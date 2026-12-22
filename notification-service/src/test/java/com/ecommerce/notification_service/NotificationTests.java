package com.ecommerce.notification_service;

import com.ecommerce.notification_service.event.OrderListener;
import com.ecommerce.notification_service.repository.NotificationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import static org.assertj.core.api.Assertions.*;

@ActiveProfiles("test")
@SpringBootTest
class NotificationTests {

    @Autowired OrderListener listener;
    @Autowired NotificationRepository notifications;

    @Test
    void duplicateEventProducesOnlyOneNotification() {
        String payload = """
                {"eventId":"order-1","orderId":1,"customerId":10,"total":9.99,"createdAt":"2026-01-01T00:00:00Z"}
                """;
        listener.receive(payload);
        listener.receive(payload);
        assertThat(notifications.count()).isEqualTo(1);
        assertThatThrownBy(() -> listener.receive("{}")).isInstanceOf(RuntimeException.class);
    }

}
