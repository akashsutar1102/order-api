package com.example.orders.service;

import com.example.orders.dto.CreateOrderRequest;
import com.example.orders.exception.OrderNotFoundException;
import com.example.orders.model.Order;
import com.example.orders.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class OrderService {
    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final FileWriterService fileWriterService;

    @Autowired
    public OrderService(OrderRepository orderRepository, FileWriterService fileWriterService) {
        this.orderRepository = orderRepository;
        this.fileWriterService = fileWriterService;
    }

    public Order createOrder(CreateOrderRequest request) {
        logger.info("Creating order for customer: {}", request.getCustomerId());

        Order order = new Order(
                request.getCustomerId(),
                request.getProduct(),
                request.getAmount()
        );

        Order savedOrder = orderRepository.save(order);
        logger.info("Order created successfully: {}", savedOrder.getOrderId());

        // Write to file for Camel processing (BONUS 1)
        fileWriterService.writeOrderToFile(savedOrder);

        return savedOrder;
    }

    public Order getOrderById(String orderId) {
        logger.info("Fetching order by ID: {}", orderId);

        return orderRepository.findById(orderId)
                .orElseThrow(() -> {
                    logger.warn("Order not found: {}", orderId);
                    return new OrderNotFoundException("Order not found with ID: " + orderId);
                });
    }

    public List<Order> getOrdersByCustomerId(String customerId) {
        logger.info("Fetching orders for customer: {}", customerId);

        List<Order> orders = orderRepository.findByCustomerId(customerId);
        logger.info("Found {} orders for customer: {}", orders.size(), customerId);

        return orders;
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
}