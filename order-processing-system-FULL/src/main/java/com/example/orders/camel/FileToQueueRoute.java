package com.example.orders.camel;

import com.example.orders.model.Order;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class FileToQueueRoute extends RouteBuilder {
    private static final Logger logger = LoggerFactory.getLogger(FileToQueueRoute.class);

    @Override
    public void configure() throws Exception {

        onException(Exception.class)
                .handled(true)
                .log("Error processing file: ${exception.message}")
                .to("file:error/orders");

        from("file:input/orders?delete=true&moveFailed=../error/orders")
                .routeId("file-to-queue-route")
                .log("Processing file: ${header.CamelFileName}")
                .unmarshal().json(JsonLibrary.Jackson, Order.class)
                .process(exchange -> {
                    Order order = exchange.getIn().getBody(Order.class);

                    // Validate order
                    if (order.getOrderId() == null || order.getOrderId().isEmpty()) {
                        throw new IllegalArgumentException("OrderId cannot be null");
                    }
                    if (order.getCustomerId() == null || order.getCustomerId().isEmpty()) {
                        throw new IllegalArgumentException("CustomerId cannot be null");
                    }
                    if (order.getAmount() == null || order.getAmount() <= 0) {
                        throw new IllegalArgumentException("Amount must be greater than 0");
                    }

                    logger.info("File validated | FileName={} | OrderId={}",
                            exchange.getIn().getHeader("CamelFileName"),
                            order.getOrderId());
                })
                .marshal().json(JsonLibrary.Jackson)
                .to("activemq:queue:ORDER.CREATED.QUEUE")
                .log("Order sent to queue | OrderId=${body.orderId}");
    }
}