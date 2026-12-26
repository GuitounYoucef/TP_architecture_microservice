package com.example.esb_service.dto;

import java.util.List;

public class OrderRequest {

    private String clientId;
    private List<String> productIds;

    public OrderRequest() {
    }

    public OrderRequest(String clientId, List<String> productIds) {
        this.clientId = clientId;
        this.productIds = productIds;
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
}