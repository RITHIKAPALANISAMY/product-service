package com.kce.shopverse.product.dto;

import java.util.List;

public class CompareResponse {

    private List<CompareProductDTO> comparedProducts;
    private CompareProductDTO bestProduct;
    private String reason;

    /* ================= CONSTRUCTORS ================= */

    public CompareResponse() {
    }

    // Constructor with 3 parameters (your current usage)
    public CompareResponse(List<CompareProductDTO> comparedProducts,
                           CompareProductDTO bestProduct,
                           String reason) {
        this.comparedProducts = comparedProducts;
        this.bestProduct = bestProduct;
        this.reason = reason;
    }

    /* ================= GETTERS ================= */

    public List<CompareProductDTO> getComparedProducts() {
        return comparedProducts;
    }

    public CompareProductDTO getBestProduct() {
        return bestProduct;
    }

    public String getReason() {
        return reason;
    }

    /* ================= SETTERS ================= */

    public void setComparedProducts(List<CompareProductDTO> comparedProducts) {
        this.comparedProducts = comparedProducts;
    }

    public void setBestProduct(CompareProductDTO bestProduct) {
        this.bestProduct = bestProduct;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}