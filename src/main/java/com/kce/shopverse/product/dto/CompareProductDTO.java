package com.kce.shopverse.product.dto;

import java.util.List;

public class CompareProductDTO {

    private String id;
    private String title;
    private String brand;

    private Double price;
    private Double mrp;
    private Double discount;

    private Double rating;
    private Integer reviewCount;
    private Integer stock;

    private Double score;   // Smart Score (0-100)

    private List<String> images;

    public CompareProductDTO() {
    }

    public CompareProductDTO(String id,
                             String title,
                             String brand,
                             Double price,
                             Double mrp,
                             Double discount,
                             Double rating,
                             Integer reviewCount,
                             Integer stock,
                             Double score,
                             List<String> images) {
        this.id = id;
        this.title = title;
        this.brand = brand;
        this.price = price;
        this.mrp = mrp;
        this.discount = discount;
        this.rating = rating;
        this.reviewCount = reviewCount;
        this.stock = stock;
        this.score = score;
        this.images = images;
    }

    /* ================= GETTERS ================= */

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getBrand() { return brand; }
    public Double getPrice() { return price; }
    public Double getMrp() { return mrp; }
    public Double getDiscount() { return discount; }
    public Double getRating() { return rating; }
    public Integer getReviewCount() { return reviewCount; }
    public Integer getStock() { return stock; }
    public Double getScore() { return score; }
    public List<String> getImages() { return images; }

    /* ================= SETTERS ================= */

    public void setId(String id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setBrand(String brand) { this.brand = brand; }
    public void setPrice(Double price) { this.price = price; }
    public void setMrp(Double mrp) { this.mrp = mrp; }
    public void setDiscount(Double discount) { this.discount = discount; }
    public void setRating(Double rating) { this.rating = rating; }
    public void setReviewCount(Integer reviewCount) { this.reviewCount = reviewCount; }
    public void setStock(Integer stock) { this.stock = stock; }
    public void setScore(Double score) { this.score = score; }
    public void setImages(List<String> images) { this.images = images; }
}