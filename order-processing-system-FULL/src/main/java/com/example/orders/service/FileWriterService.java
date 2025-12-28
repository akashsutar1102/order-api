package com.example.orders.service;

import com.example.orders.model.Order;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class FileWriterService {
    private static final Logger logger = LoggerFactory.getLogger(FileWriterService.class);
    private static final String INPUT_ORDERS_PATH = "input/orders";
    private static final String ERROR_ORDERS_PATH = "error/orders";

    private final ObjectMapper objectMapper;

    public FileWriterService() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    @PostConstruct
    public void init() {
        createDirectories();
    }

    private void createDirectories() {
        try {
            Files.createDirectories(Paths.get(INPUT_ORDERS_PATH));
            Files.createDirectories(Paths.get(ERROR_ORDERS_PATH));
            logger.info("Created directories for order files");
        } catch (IOException e) {
            logger.error("Failed to create directories", e);
        }
    }

    public void writeOrderToFile(Order order) {
        try {
            String fileName = String.format("order-%s.json", order.getOrderId());
            Path filePath = Paths.get(INPUT_ORDERS_PATH, fileName);

            objectMapper.writeValue(filePath.toFile(), order);

            logger.info("Order written to file | OrderId={} | FileName={}",
                    order.getOrderId(), fileName);
        } catch (IOException e) {
            logger.error("Failed to write order to file | OrderId={}",
                    order.getOrderId(), e);
        }
    }
}