package com.kce.shopverse.product.service;

import com.kce.shopverse.product.model.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.kce.shopverse.product.dto.RatingBreakdownDTO;

import org.springframework.data.domain.Page;

import java.util.List;

public interface ReviewService {

    /* =========================================================
       BUYER
    ========================================================= */

    Review addReview(Review review);

    Review updateReview(String reviewId, int rating, String comment);

    void deleteReviewByBuyer(String reviewId, String buyerEmail);

    List<Review> getReviewsByBuyer(String buyerEmail);


    /* =========================================================
       PRODUCT PAGE
    ========================================================= */

    Page<Review> getApprovedReviews(String productId, int page, int size);

    double getAverageRating(String productId);
    

    RatingBreakdownDTO getRatingBreakdown(String productId);


    /* =========================================================
       SELLER
    ========================================================= */

    Review replyToReview(String reviewId, String sellerReply);


    /* =========================================================
       ADMIN
    ========================================================= */

    List<Review> getPendingReviews();

    Review approveReview(String reviewId);

    void deleteReview(String reviewId);
    
    Page<Review> getReviewsWithoutReply(
            String sellerEmail,
            Pageable pageable
    );
}