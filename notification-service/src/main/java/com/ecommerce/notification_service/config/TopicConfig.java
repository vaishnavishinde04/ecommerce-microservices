package com.ecommerce.notification_service.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.*;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class TopicConfig {
    @Bean
    NewTopic ordersTopic() {
        return TopicBuilder.name("order-created").partitions(1).replicas(1).build();
    }
}
