package com.ecommerce.order.service;

import com.ecommerce.order.client.UserClient;
import com.ecommerce.order.client.ProductClient;
import com.ecommerce.order.dto.OrderRequest;
import com.ecommerce.order.dto.ProductResponse;
import com.ecommerce.order.entity.Order;
import com.ecommerce.order.exception.InsufficientStockException;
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

    private final ObjectMapper objectMapper;

    public OrderService(
            UserClient userClient,
            ProductClient productClient,
            OrderRepository orderRepository,
            ObjectMapper objectMapper) {

        this.userClient = userClient;
        this.productClient = productClient;
        this.orderRepository = orderRepository;
        this.objectMapper = objectMapper;
    }

    public Order createOrder(OrderRequest request) {

        // 1. Fetch user details
        Object user = userClient.getUserById(request.getUserId());

        // 2. Fetch product details using Feign Client
        ProductResponse product =
                productClient.getProductById(request.getProductId());

        // 3. Validate quantity
        if (request.getQuantity() == null || request.getQuantity() <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        // 4. Calculate total amount
        BigDecimal totalAmount = product.getPrice()
                .multiply(BigDecimal.valueOf(request.getQuantity()));

        // 5. Create order object
        Order order = new Order();

        order.setUserId(request.getUserId());
        order.setProductId(request.getProductId());
        order.setQuantity(request.getQuantity());
        order.setTotalAmount(totalAmount);

        // 6. Reduce product stock using Feign Client
        try {

            productClient.reduceProductStock(
                    request.getProductId(),
                    request.getQuantity()
            );

        } catch (FeignException.Conflict ex) {

            // Default error message
            String message = "Insufficient product stock";

            try {
                JsonNode response =
                        objectMapper.readTree(ex.contentUTF8());

                if (response.hasNonNull("message")) {
                    message = response.get("message").asText();
                }

            } catch (Exception ignored) {
                // Use default message if response parsing fails
            }

            throw new InsufficientStockException(message);
        }

        // 7. Save order only after successful stock reduction
        return orderRepository.save(order);
    }

}