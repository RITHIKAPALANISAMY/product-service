package com.kce.shopverse.product.service.impl;

import com.kce.shopverse.product.dto.RatingBreakdownDTO;
import com.kce.shopverse.product.model.Review;
import com.kce.shopverse.product.repository.ReviewRepository;
import com.kce.shopverse.product.service.ReviewService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class ReviewServiceImpl implements ReviewService {

    @Autowired
    private ReviewRepository repository;

    @Autowired
    private RestTemplate restTemplate;

    private static final String ORDER_SERVICE_URL =
            "http://localhost:8085/api/orders/buyer/";

    /* =========================================================
       BUYER: ADD REVIEW
    ========================================================= */

    @Override
    public Review addReview(Review review) {

        repository.findByProductIdAndBuyerEmail(
                review.getProductId(),
                review.getBuyerEmail()
        ).ifPresent(r -> {
            throw new RuntimeException("You already reviewed this product");
        });

        boolean delivered = hasDeliveredOrder(
                review.getBuyerEmail(),
                review.getProductId()
        );

        if (!delivered) {
            throw new RuntimeException("Only delivered products can be reviewed");
        }

        review.setVerifiedPurchase(true);
        review.setApproved(true);  // Auto approve
        review.setReviewDate(LocalDateTime.now());

        return repository.save(review);
    }

    /* =========================================================
       BUYER: UPDATE REVIEW
    ========================================================= */

    @Override
    public Review updateReview(String reviewId, int rating, String comment) {

        Review review = repository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found"));

        review.setRating(rating);
        review.setComment(comment);
        review.setApproved(false); // Re-approval required
        review.setReviewDate(LocalDateTime.now());

        return repository.save(review);
    }

    /* =========================================================
       BUYER: DELETE OWN REVIEW
    ========================================================= */

    @Override
    public void deleteReviewByBuyer(String reviewId, String buyerEmail) {

        Review review = repository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found"));

        if (!review.getBuyerEmail().equals(buyerEmail)) {
            throw new RuntimeException("Unauthorized delete attempt");
        }

        repository.deleteById(reviewId);
    }

    /* =========================================================
       BUYER: GET REVIEWS BY BUYER
    ========================================================= */

    @Override
    public List<Review> getReviewsByBuyer(String buyerEmail) {
        return repository.findByBuyerEmail(buyerEmail);
    }

    /* =========================================================
       CHECK DELIVERED ORDER FROM ORDER SERVICE
    ========================================================= */

    private boolean hasDeliveredOrder(String buyerEmail, String productId) {

        try {
            String url = ORDER_SERVICE_URL + buyerEmail;

            List<?> orders = restTemplate.getForObject(url, List.class);

            if (orders == null) return false;

            return orders.stream().anyMatch(order -> {
                Map<?, ?> orderMap = (Map<?, ?>) order;

                if (!"DELIVERED".equals(orderMap.get("status")))
                    return false;

                List<?> items = (List<?>) orderMap.get("items");
                if (items == null) return false;

                return items.stream().anyMatch(item -> {
                    Map<?, ?> itemMap = (Map<?, ?>) item;
                    return productId.equals(itemMap.get("productId"));
                });
            });

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /* =========================================================
       GET APPROVED REVIEWS (PRODUCT PAGE)
    ========================================================= */

    @Override
    public Page<Review> getApprovedReviews(String productId, int page, int size) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "reviewDate")
        );

        return repository.findByProductIdAndApprovedTrue(productId, pageable);
    }

    /* =========================================================
       AVERAGE RATING
    ========================================================= */

    @Override
    public double getAverageRating(String productId) {

        List<Review> reviews =
                repository.findByProductIdAndApprovedTrue(productId);

        if (reviews.isEmpty()) return 0;

        return reviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0);
    }

    /* =========================================================
       RATING BREAKDOWN
    ========================================================= */

    @Override
    public RatingBreakdownDTO getRatingBreakdown(String productId) {

        long five = repository.countByProductIdAndRatingAndApprovedTrue(productId, 5);
        long four = repository.countByProductIdAndRatingAndApprovedTrue(productId, 4);
        long three = repository.countByProductIdAndRatingAndApprovedTrue(productId, 3);
        long two = repository.countByProductIdAndRatingAndApprovedTrue(productId, 2);
        long one = repository.countByProductIdAndRatingAndApprovedTrue(productId, 1);

        long total = repository.countByProductIdAndApprovedTrue(productId);

        double average = getAverageRating(productId);

        return new RatingBreakdownDTO(
                total,
                five,
                four,
                three,
                two,
                one,
                average
        );
    }

    /* =========================================================
       SELLER REPLY
    ========================================================= */

    @Override
    public Review replyToReview(String reviewId, String sellerReply) {

        Review review = repository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found"));

        review.setSellerReply(sellerReply);
        review.setReplyDate(LocalDateTime.now());

        return repository.save(review);
    }
    /* =========================================================
       ADMIN
    ========================================================= */

    @Override
    public List<Review> getPendingReviews() {
        return repository.findByApprovedFalse();
    }

    @Override
    public Review approveReview(String reviewId) {

        Review review = repository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found"));

        review.setApproved(true);
        return repository.save(review);
    }

    @Override
    public void deleteReview(String reviewId) {
        repository.deleteById(reviewId);
    }
    
    @Override
    public Page<Review> getReviewsWithoutReply(Pageable pageable) {
        return repository.findPendingSellerReplies(pageable);
    }
}