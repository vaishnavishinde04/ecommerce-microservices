package com.ecommerce.notification_service.event;

import com.ecommerce.notification_service.entity.Notification;
import com.ecommerce.notification_service.repository.NotificationRepository;
import org.slf4j.*;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class OrderListener {
    private static final Logger log = LoggerFactory.getLogger(OrderListener.class);
    private final NotificationRepository notifications;
    private final JsonMapper json;

    public OrderListener(NotificationRepository notifications, JsonMapper json) {
        this.notifications = notifications;
        this.json = json;
    }

    @KafkaListener(topics = "order-created")
    public void receive(String payload) {
        var event = json.readValue(payload, OrderCreated.class);
        if (event.orderId() <= 0 || event.customerId() <= 0 || event.total() == null ||
                !("order-" + event.orderId()).equals(event.eventId())) {
            throw new IllegalArgumentException("Invalid order event");
        }
        if (notifications.existsById(event.eventId())) {
            log.debug("Ignoring duplicate {}", event.eventId());
            return;
        }
        String message = "Order " + event.orderId() + " placed. Total " + event.total();
        notifications.save(new Notification(event.eventId(), event.customerId(), message));
        log.info("Notification stored for {}", event.eventId());
    }
}
