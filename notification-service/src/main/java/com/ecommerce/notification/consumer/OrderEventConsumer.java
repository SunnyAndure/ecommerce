package com.ecommerce.notification.consumer;

import com.ecommerce.notification.event.OrderCreatedEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class OrderEventConsumer {

    @KafkaListener(
            topics = "order-created",
            groupId = "notification-group"
    )
    public void consume(OrderCreatedEvent event) {

        System.out.println("========== KAFKA EVENT RECEIVED ==========");
        System.out.println("Order ID: " + event.orderId());
        System.out.println("User ID: " + event.userId());
        System.out.println("Product ID: " + event.productId());
        System.out.println("Quantity: " + event.quantity());
        System.out.println("Total Amount: " + event.totalAmount());
        System.out.println("Status: " + event.status());
        System.out.println("==========================================");
    }
}