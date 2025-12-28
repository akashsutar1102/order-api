package com.example.orders.camel;

import com.example.orders.model.Order;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class QueueConsumerRoute extends RouteBuilder {
    private static final Logger logger = LoggerFactory.getLogger(QueueConsumerRoute.class);

    @Override
    public void configure() throws Exception {

        from("activemq:queue:ORDER.CREATED.QUEUE")
                .routeId("queue-consumer-route")
                .unmarshal().json(JsonLibrary.Jackson, Order.class)
                .process(exchange -> {
                    Order order = exchange.getIn().getBody(Order.class);

                    logger.info("Order processed | OrderId={} | CustomerId={} | Amount={}",
                            order.getOrderId(),
                            order.getCustomerId(),
                            order.getAmount());
                })
                .log("Message acknowledged from queue");
    }
}