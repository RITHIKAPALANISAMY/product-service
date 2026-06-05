package com.kce.shopverse.product.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Document(collection = "reviews")
public class Review {

    @Id
    private String id;

    @NotBlank(message = "Product ID is required")
    private String productId;

    @NotBlank(message = "Buyer email is required")
    private String buyerEmail;

    // ✅ NEW FIELD
    private String sellerEmail;

    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Rating must be minimum 1")
    @Max(value = 5, message = "Rating must be maximum 5")
    private Integer rating;

    @NotBlank(message = "Comment cannot be empty")
    private String comment;

    /* ================= BUSINESS FIELDS ================= */

    private boolean verifiedPurchase = false;

    private boolean approved = false;

    private String sellerReply;

    private LocalDateTime replyDate;

    private LocalDateTime reviewDate;

    /* ================= AUTO SET REVIEW DATE ================= */

    public void setReviewDate(LocalDateTime reviewDate) {
        this.reviewDate =
                reviewDate == null
                        ? LocalDateTime.now()
                        : reviewDate;
    }

    /* ================= GETTERS & SETTERS ================= */

    public String getId() {
        return id;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getBuyerEmail() {
        return buyerEmail;
    }

    public void setBuyerEmail(String buyerEmail) {
        this.buyerEmail = buyerEmail;
    }

    // ✅ NEW GETTER
    public String getSellerEmail() {
        return sellerEmail;
    }

    // ✅ NEW SETTER
    public void setSellerEmail(String sellerEmail) {
        this.sellerEmail = sellerEmail;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public boolean isVerifiedPurchase() {
        return verifiedPurchase;
    }

    public void setVerifiedPurchase(boolean verifiedPurchase) {
        this.verifiedPurchase = verifiedPurchase;
    }

    public boolean isApproved() {
        return approved;
    }

    public void setApproved(boolean approved) {
        this.approved = approved;
    }

    public String getSellerReply() {
        return sellerReply;
    }

    public void setSellerReply(String sellerReply) {
        this.sellerReply = sellerReply;
    }

    public LocalDateTime getReplyDate() {
        return replyDate;
    }

    public void setReplyDate(LocalDateTime replyDate) {
        this.replyDate = replyDate;
    }

    public LocalDateTime getReviewDate() {
        return reviewDate;
    }
}