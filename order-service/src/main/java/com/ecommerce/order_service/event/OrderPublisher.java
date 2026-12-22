package com.ecommerce.order_service.event;

import com.ecommerce.order_service.repository.OrderRepository;
import java.util.concurrent.TimeUnit;
import org.slf4j.*;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class OrderPublisher {
    private static final Logger log = LoggerFactory.getLogger(OrderPublisher.class);
    private final OrderRepository orders;
    private final KafkaTemplate<String, String> kafka;
    private final JsonMapper json;

    public OrderPublisher(OrderRepository orders, KafkaTemplate<String, String> kafka, JsonMapper json) {
        this.orders = orders;
        this.kafka = kafka;
        this.json = json;
    }

    // A separate query can see only committed orders. Keep the flag until Kafka acknowledges.
    @Scheduled(fixedDelayString = "${orders.publish-ms:3000}")
    public void publish() {
        for (var order : orders.findTop50ByEventPendingTrueOrderByIdAsc()) {
            var event = new OrderCreated("order-" + order.id(), order.id(), order.customerId(),
                    order.total(), order.createdAt());
            try {
                kafka.send("order-created", event.eventId(), json.writeValueAsString(event)).get(12, TimeUnit.SECONDS);
                orders.published(order.id());
                log.info("Published {}", event.eventId());
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                return;
            } catch (Exception ex) {
                log.warn("Will retry {} after {}", event.eventId(), ex.getClass().getSimpleName());
                return;
            }
        }
    }
}
