package com.kce.shopverse.product.service.impl;

import com.kce.shopverse.product.dto.RatingBreakdownDTO;
import com.kce.shopverse.product.model.Product;
import com.kce.shopverse.product.model.Review;
import com.kce.shopverse.product.repository.ProductRepository;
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
    private ProductRepository productRepository;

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
            throw new RuntimeException(
                    "You already reviewed this product"
            );
        });

        boolean delivered = hasDeliveredOrder(
                review.getBuyerEmail(),
                review.getProductId()
        );

        if (!delivered) {
            throw new RuntimeException(
                    "Only delivered products can be reviewed"
            );
        }

        // GET PRODUCT
        Product product = productRepository
                .findById(review.getProductId())
                .orElseThrow(() ->
                        new RuntimeException("Product not found")
                );

        // SAVE SELLER EMAIL
        review.setSellerEmail(
                product.getSellerEmail()
        );

        review.setVerifiedPurchase(true);

        review.setApproved(true);

        review.setReviewDate(LocalDateTime.now());

        Review saved = repository.save(review);

        updateProductRating(review.getProductId());

        return saved;
    }

    /* =========================================================
       BUYER: UPDATE REVIEW
    ========================================================= */

    @Override
    public Review updateReview(
            String reviewId,
            int rating,
            String comment
    ) {

        Review review = repository.findById(reviewId)
                .orElseThrow(() ->
                        new RuntimeException("Review not found")
                );

        review.setRating(rating);
        review.setComment(comment);
        review.setApproved(false);
        review.setReviewDate(LocalDateTime.now());

        Review updated = repository.save(review);

        updateProductRating(review.getProductId());

        return updated;
    }

    /* =========================================================
       DELETE REVIEW
    ========================================================= */

    @Override
    public void deleteReviewByBuyer(
            String reviewId,
            String buyerEmail
    ) {

        Review review = repository.findById(reviewId)
                .orElseThrow(() ->
                        new RuntimeException("Review not found")
                );

        if (!review.getBuyerEmail().equals(buyerEmail)) {
            throw new RuntimeException(
                    "Unauthorized delete attempt"
            );
        }

        String productId = review.getProductId();

        repository.deleteById(reviewId);

        updateProductRating(productId);
    }

    /* =========================================================
       ADMIN APPROVE REVIEW
    ========================================================= */

    @Override
    public Review approveReview(String reviewId) {

        Review review = repository.findById(reviewId)
                .orElseThrow(() ->
                        new RuntimeException("Review not found")
                );

        review.setApproved(true);

        Review approved = repository.save(review);

        updateProductRating(review.getProductId());

        return approved;
    }

    /* =========================================================
       ADMIN DELETE REVIEW
    ========================================================= */

    @Override
    public void deleteReview(String reviewId) {

        Review review = repository.findById(reviewId)
                .orElseThrow(() ->
                        new RuntimeException("Review not found")
                );

        String productId = review.getProductId();

        repository.deleteById(reviewId);

        updateProductRating(productId);
    }

    /* =========================================================
       UPDATE PRODUCT RATING
    ========================================================= */

    private void updateProductRating(String productId) {

        List<Review> approvedReviews =
                repository.findByProductIdAndApprovedTrue(productId);

        double average = 0;

        int total = approvedReviews.size();

        if (total > 0) {

            average = approvedReviews.stream()
                    .mapToInt(Review::getRating)
                    .average()
                    .orElse(0);
        }

        Product product = productRepository
                .findById(productId)
                .orElseThrow(() ->
                        new RuntimeException("Product not found")
                );

        product.setAverageRating(average);

        product.setTotalReviews(total);

        productRepository.save(product);
    }

    /* =========================================================
       GET REVIEWS BY BUYER
    ========================================================= */

    @Override
    public List<Review> getReviewsByBuyer(String buyerEmail) {

        return repository.findByBuyerEmail(buyerEmail);
    }

    /* =========================================================
       GET APPROVED REVIEWS
    ========================================================= */

    @Override
    public Page<Review> getApprovedReviews(
            String productId,
            int page,
            int size
    ) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "reviewDate")
        );

        return repository.findByProductIdAndApprovedTrue(
                productId,
                pageable
        );
    }

    /* =========================================================
       GET AVERAGE RATING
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
       GET RATING BREAKDOWN
    ========================================================= */

    @Override
    public RatingBreakdownDTO getRatingBreakdown(
            String productId
    ) {

        long five =
                repository.countByProductIdAndRatingAndApprovedTrue(
                        productId,
                        5
                );

        long four =
                repository.countByProductIdAndRatingAndApprovedTrue(
                        productId,
                        4
                );

        long three =
                repository.countByProductIdAndRatingAndApprovedTrue(
                        productId,
                        3
                );

        long two =
                repository.countByProductIdAndRatingAndApprovedTrue(
                        productId,
                        2
                );

        long one =
                repository.countByProductIdAndRatingAndApprovedTrue(
                        productId,
                        1
                );

        long total =
                repository.countByProductIdAndApprovedTrue(productId);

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
    public Review replyToReview(
            String reviewId,
            String sellerReply
    ) {

        Review review = repository.findById(reviewId)
                .orElseThrow(() ->
                        new RuntimeException("Review not found")
                );

        review.setSellerReply(sellerReply);

        review.setReplyDate(LocalDateTime.now());

        return repository.save(review);
    }

    /* =========================================================
       ADMIN PENDING REVIEWS
    ========================================================= */

    @Override
    public List<Review> getPendingReviews() {

        return repository.findByApprovedFalse();
    }

    /* =========================================================
       SELLER REVIEWS
    ========================================================= */

    @Override
    public Page<Review> getReviewsWithoutReply(
            String sellerEmail,
            Pageable pageable
    ) {

        return repository.findSellerReviewsPendingReply(
                sellerEmail,
                pageable
        );
    }
    
    

    /* =========================================================
       ORDER VALIDATION
    ========================================================= */

    private boolean hasDeliveredOrder(
            String buyerEmail,
            String productId
    ) {

        try {

            String url =
                    ORDER_SERVICE_URL + buyerEmail;

            Map<?, ?> response =
                    restTemplate.getForObject(
                            url,
                            Map.class
                    );

            if (response == null) return false;

            List<?> orders =
                    (List<?>) response.get("content");

            if (orders == null) return false;

            return orders.stream().anyMatch(order -> {

                Map<?, ?> orderMap =
                        (Map<?, ?>) order;

                Object statusObj =
                        orderMap.get("status");

                if (statusObj == null)
                    return false;

                String status =
                        statusObj.toString();

                if (!status.equalsIgnoreCase("DELIVERED"))
                    return false;

                List<?> items =
                        (List<?>) orderMap.get("items");

                if (items == null)
                    return false;

                return items.stream().anyMatch(item -> {

                    Map<?, ?> itemMap =
                            (Map<?, ?>) item;

                    Object productIdObj =
                            itemMap.get("productId");

                    if (productIdObj == null)
                        return false;

                    return productId.equals(
                            productIdObj.toString()
                    );
                });
            });

        } catch (Exception e) {

            e.printStackTrace();

            return false;
        }
    }
}