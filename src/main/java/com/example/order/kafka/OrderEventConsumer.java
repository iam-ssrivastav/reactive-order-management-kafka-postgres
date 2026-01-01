package com.example.order.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class OrderEventConsumer {
    private static final Logger logger = LoggerFactory.getLogger(OrderEventConsumer.class);

    @KafkaListener(topics = "${app.kafka.topics.order-events}", groupId = "order-group")
    public void consumeOrderEvent(String message) {
        logger.info("Consumed Order Event: {}", message);
        // Additional logic like sending email or updating analytics can go here
    }
}
