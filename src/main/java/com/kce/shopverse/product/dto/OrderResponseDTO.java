package com.kce.shopverse.product.dto;

import java.util.List;

public class OrderResponseDTO {

    private String id;
    private String status;
    private List<OrderItemDTO> items;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public List<OrderItemDTO> getItems() { return items; }
    public void setItems(List<OrderItemDTO> items) { this.items = items; }
}