
package com.ecommerce.order.service;

import com.ecommerce.order.client.UserClient;
import com.ecommerce.order.client.ProductClient;
import com.ecommerce.order.dto.OrderRequest;
import com.ecommerce.order.dto.ProductResponse;
import com.ecommerce.order.entity.Order;
import com.ecommerce.order.event.OrderCreatedEvent;
import com.ecommerce.order.exception.InsufficientStockException;
import com.ecommerce.order.producer.OrderEventProducer;
import com.ecommerce.order.repository.OrderRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.FeignException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class OrderService {

    private final UserClient userClient;
    private final ProductClient productClient;
    private final OrderRepository orderRepository;
    private final OrderEventProducer orderEventProducer;
    private final ObjectMapper objectMapper;

    public OrderService(
            UserClient userClient,
            ProductClient productClient,
            OrderRepository orderRepository,
            OrderEventProducer orderEventProducer,
            ObjectMapper objectMapper) {

        this.userClient = userClient;
        this.productClient = productClient;
        this.orderRepository = orderRepository;
        this.orderEventProducer = orderEventProducer;
        this.objectMapper = objectMapper;
    }

    public Order createOrder(OrderRequest request) {

        // 1. Validate quantity
        if (request.getQuantity() == null
                || request.getQuantity() <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        // 2. Validate user using Feign Client
        Object user = userClient.getUserById(
                request.getUserId()
        );

        // 3. Fetch product details
        ProductResponse product =
                productClient.getProductById(
                        request.getProductId()
                );

        // 4. Calculate total amount
        BigDecimal totalAmount = product.getPrice()
                .multiply(
                        BigDecimal.valueOf(request.getQuantity())
                );

        // 5. Create order object
        Order order = new Order();

        order.setUserId(request.getUserId());
        order.setProductId(request.getProductId());
        order.setQuantity(request.getQuantity());
        order.setTotalAmount(totalAmount);

        // 6. Reduce product stock
        try {

            productClient.reduceProductStock(
                    request.getProductId(),
                    request.getQuantity()
            );

        } catch (FeignException.Conflict ex) {

            String message = "Insufficient product stock";

            try {
                JsonNode response =
                        objectMapper.readTree(ex.contentUTF8());

                if (response.hasNonNull("message")) {
                    message = response.get("message").asText();
                }

            } catch (Exception ignored) {
                // Use default message
            }

            throw new InsufficientStockException(message);
        }

        // 7. Save order in MySQL
        Order savedOrder = orderRepository.save(order);

        // 8. Create Kafka event
        OrderCreatedEvent event = new OrderCreatedEvent(
                savedOrder.getId(),
                savedOrder.getUserId(),
                savedOrder.getProductId(),
                savedOrder.getQuantity(),
                savedOrder.getTotalAmount(),
                "CREATED"
        );

        // 9. Publish event to Kafka
        orderEventProducer.publishOrderCreated(event);

        // 10. Return saved order
        return savedOrder;
    }
}
