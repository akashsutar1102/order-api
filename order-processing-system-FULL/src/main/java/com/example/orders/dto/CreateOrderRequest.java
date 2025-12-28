package com.example.orders.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;

public class CreateOrderRequest {
    @NotBlank(message = "Customer ID must not be null or empty")
    private String customerId;

    @NotBlank(message = "Product must not be null or empty")
    private String product;

    @NotNull(message = "Amount must not be null")
    @Positive(message = "Amount must be greater than 0")
    private Double amount;

    public CreateOrderRequest() {
    }

    public CreateOrderRequest(String customerId, String product, Double amount) {
        this.customerId = customerId;
        this.product = product;
        this.amount = amount;
    }

    // Getters and Setters
    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getProduct() {
        return product;
    }

    public void setProduct(String product) {
        this.product = product;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }
}

// Response DTO
class CreateOrderResponse {
    private String orderId;
    private String status;

    public CreateOrderResponse(String orderId, String status) {
        this.orderId = orderId;
        this.status = status;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}