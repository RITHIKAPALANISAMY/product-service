package com.kce.shopverse.product.dto;

import java.util.List;

public class CompareRequest {

    private List<String> productIds;   // MUST be String (because Product id is String)

    public CompareRequest() {
    }

    public CompareRequest(List<String> productIds) {
        this.productIds = productIds;
    }

    public List<String> getProductIds() {
        return productIds;
    }

    public void setProductIds(List<String> productIds) {
        this.productIds = productIds;
    }
}