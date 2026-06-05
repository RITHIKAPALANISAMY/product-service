package com.kce.shopverse.product.controller;

import com.kce.shopverse.product.dto.RatingBreakdownDTO;
import com.kce.shopverse.product.model.Review;
import com.kce.shopverse.product.service.ReviewService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@CrossOrigin(origins = "*")
public class ReviewController {

    @Autowired
    private ReviewService service;

    /* =========================================================
       BUYER: ADD REVIEW (Delivered Only)
    ========================================================= */
    @PostMapping
    public Review addReview(@RequestBody Review review) {
        return service.addReview(review);
    }


    /* =========================================================
       PUBLIC: GET APPROVED REVIEWS (PAGINATION)
    ========================================================= */
    @GetMapping("/{productId}")
    public Page<Review> getApprovedReviews(
            @PathVariable String productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        return service.getApprovedReviews(productId, page, size);
    }

    /* =========================================================
       PUBLIC: GET AVERAGE RATING
    ========================================================= */
    @GetMapping("/{productId}/average")
    public double getAverageRating(
            @PathVariable String productId
    ) {
        return service.getAverageRating(productId);
    }

    /* =========================================================
       PUBLIC: GET RATING BREAKDOWN
    ========================================================= */
    @GetMapping("/{productId}/breakdown")
    public RatingBreakdownDTO getRatingBreakdown(
            @PathVariable String productId
    ) {
        return service.getRatingBreakdown(productId);
    }

    /* =========================================================
       SELLER: REPLY TO REVIEW
    ========================================================= */
    @PutMapping("/{reviewId}/reply")
    public Review replyToReview(
            @PathVariable String reviewId,
            @RequestParam String reply
    ) {
        return service.replyToReview(reviewId, reply);
    }

    /* =========================================================
       ADMIN: MODERATION
    ========================================================= */

    @GetMapping("/admin/pending")
    public List<Review> getPendingReviews() {
        return service.getPendingReviews();
    }

    @PutMapping("/admin/{reviewId}/approve")
    public Review approveReview(
            @PathVariable String reviewId
    ) {
        return service.approveReview(reviewId);
    }

    @DeleteMapping("/admin/{reviewId}")
    public void deleteReview(
            @PathVariable String reviewId
    ) {
        service.deleteReview(reviewId);
    }

    @GetMapping("/buyer/{email}")
    public List<Review> getReviewsByBuyer(
            @PathVariable String email
    ) {
        return service.getReviewsByBuyer(email);
    }

    /* =========================================================
       SELLER: GET REVIEWS WITHOUT REPLY
    ========================================================= */

    @GetMapping("/seller/pending")
    public Page<Review> getReviewsWithoutReply(
            @RequestParam String sellerEmail,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        Pageable pageable = PageRequest.of(page, size);

        return service.getReviewsWithoutReply(
                sellerEmail,
                pageable
        );
    }
    
    
    /* =========================================================
    BUYER: UPDATE REVIEW
 ========================================================= */
 @PutMapping("/{reviewId}")
 public Review updateReview(
         @PathVariable String reviewId,
         @RequestBody Review updatedReview
 ) {
     return service.updateReview(
             reviewId,
             updatedReview.getRating(),
             updatedReview.getComment()
     );
 }
}