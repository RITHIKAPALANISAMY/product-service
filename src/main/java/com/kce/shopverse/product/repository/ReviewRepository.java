package com.kce.shopverse.product.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import com.kce.shopverse.product.model.Review;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends MongoRepository<Review, String> {

    /* =========================================================
       BASIC REVIEW LOOKUP
    ========================================================= */

    Optional<Review> findByProductIdAndBuyerEmail(
            String productId,
            String buyerEmail
    );

    List<Review> findByBuyerEmail(String buyerEmail);

    /* =========================================================
       APPROVED REVIEWS
    ========================================================= */

    Page<Review> findByProductIdAndApprovedTrue(
            String productId,
            Pageable pageable
    );

    List<Review> findByProductIdAndApprovedTrue(
            String productId
    );

    long countByProductIdAndApprovedTrue(
            String productId
    );

    /* =========================================================
       ADMIN
    ========================================================= */

    List<Review> findByApprovedFalse();

    Page<Review> findByApprovedFalse(Pageable pageable);

    /* =========================================================
       RATING BREAKDOWN
    ========================================================= */

    long countByProductIdAndRatingAndApprovedTrue(
            String productId,
            int rating
    );

    /* =========================================================
       SELLER REVIEW FILTER
    ========================================================= */
    @Query("""
    		{
    		  'sellerEmail': ?0,
    		  $or: [
    		    { 'sellerReply': null },
    		    { 'sellerReply': '' }
    		  ]
    		}
    		""")
    		Page<Review> findSellerReviewsPendingReply(
    		        String sellerEmail,
    		        Pageable pageable
    		);}