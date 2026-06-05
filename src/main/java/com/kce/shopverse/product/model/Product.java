package com.kce.shopverse.product.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

@Document(collection = "products")
public class Product {

    @Id
    private String id;

    /* ================= BASIC INFO ================= */

    @NotBlank
    private String title;

    private String brand;

    @NotBlank
    private String sellerEmail;

    @NotBlank
    private String categoryId;

    /* ================= PRICING ================= */

    @NotNull
    private Double price;

    private Double mrp;
    private Double discount;   // % discount

    /* ================= INVENTORY ================= */

    @NotNull
    private Integer stock;

    /* ================= MEDIA ================= */

    private List<String> images;

    private ProductDescription description;

    /* ================= REVIEW SYSTEM ================= */

    private Double averageRating = 0.0;

    private Integer totalReviews = 0;

    /* ================= PRODUCT STATUS ================= */

    private String status = "PENDING";
    // PENDING
    // APPROVED
    // REJECTED


    /* ==================================================
                        GETTERS & SETTERS
       ================================================== */

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getSellerEmail() {
        return sellerEmail;
    }

    public void setSellerEmail(String sellerEmail) {
        this.sellerEmail = sellerEmail;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Double getMrp() {
        return mrp;
    }

    public void setMrp(Double mrp) {
        this.mrp = mrp;
    }

    public Double getDiscount() {
        return discount;
    }

    public void setDiscount(Double discount) {
        this.discount = discount;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public List<String> getImages() {
        return images;
    }

    public void setImages(List<String> images) {
        this.images = images;
    }

    public ProductDescription getDescription() {
        return description;
    }

    public void setDescription(ProductDescription description) {
        this.description = description;
    }

    public Double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(Double averageRating) {
        this.averageRating = averageRating;
    }

    public Integer getTotalReviews() {
        return totalReviews;
    }

    public void setTotalReviews(Integer totalReviews) {
        this.totalReviews = totalReviews;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}