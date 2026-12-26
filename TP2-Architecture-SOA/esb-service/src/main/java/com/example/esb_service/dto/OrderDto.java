package com.example.esb_service.dto;
import java.util.List;

public class OrderDto {

    private String id;
    private String clientId;
    private List<String> productIds;
    private double totalAmount;

    public OrderDto() {
    }

    public OrderDto(String clientId, List<String> productIds,
                    double totalAmount) {
        this.clientId = clientId;
        this.productIds = productIds;
        this.totalAmount = totalAmount;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public List<String> getProductIds() {
        return productIds;
    }

    public void setProductIds(List<String> productIds) {
        this.productIds = productIds;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }
}