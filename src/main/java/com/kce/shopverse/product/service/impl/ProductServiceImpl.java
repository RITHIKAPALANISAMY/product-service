package com.kce.shopverse.product.service.impl;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.kce.shopverse.product.dto.CompareProductDTO;
import com.kce.shopverse.product.dto.CompareRequest;
import com.kce.shopverse.product.dto.CompareResponse;
import com.kce.shopverse.product.model.Product;
import com.kce.shopverse.product.repository.ProductRepository;
import com.kce.shopverse.product.service.ProductService;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository repository;

    /* ================= SAVE ================= */
    @Override
    public Product saveProduct(Product product) {

        if (product.getSellerEmail() != null) {
            product.setSellerEmail(
                product.getSellerEmail().trim().toLowerCase()
            );
        }

        return repository.save(product);
    }

    /* ================= GET ALL ================= */
    @Override
    public List<Product> getAllProducts() {
        return repository.findAll();
    }

    /* ================= GET BY ID ================= */
    @Override
    public Product getProductById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product Not Found"));
    }

    /* ================= DELETE ================= */
    @Override
    public void deleteProduct(String id) {
        repository.deleteById(id);
    }

    /* ================= GET BY CATEGORY ================= */
    @Override
    public List<Product> getProductsByCategory(String categoryId) {
        return repository.findByCategoryId(categoryId);
    }

    /* ================= GET BY SELLER ================= */
    @Override
    public List<Product> getProductsBySeller(String sellerEmail) {

        if (sellerEmail == null) {
            throw new RuntimeException("Seller email cannot be null");
        }

        return repository.findBySellerEmailIgnoreCase(
                sellerEmail.trim().toLowerCase()
        );
    }

    /* ================= GET BY STATUS ================= */
    @Override
    public List<Product> getProductsByStatus(String status) {
        return repository.findByStatusIgnoreCase(status);
    }

    /* ================= GET APPROVED BY CATEGORY ================= */
    @Override
    public List<Product> getApprovedProductsByCategory(String categoryId) {
        return repository.findByCategoryIdAndStatus(categoryId, "APPROVED");
    }

    /* ============================================================
       ===================== COMPARE FEATURE ======================
       ============================================================ */

    @Override
    public CompareResponse compareProducts(CompareRequest request) {

        if (request == null || request.getProductIds() == null
                || request.getProductIds().size() < 2) {
            throw new RuntimeException("Minimum 2 products required for comparison");
        }

        List<Product> products = repository.findAllById(request.getProductIds());

        if (products == null || products.size() < 2) {
            throw new RuntimeException("Products not found for comparison");
        }

        /* ================= NORMALIZATION VALUES ================= */

        double maxPrice = products.stream()
                .map(Product::getPrice)
                .max(Double::compare)
                .orElse(1.0);

        double maxRating = products.stream()
                .map(p -> Optional.ofNullable(p.getAverageRating()).orElse(0.0))
                .max(Double::compare)
                .orElse(1.0);

        int maxReviews = products.stream()
                .map(p -> Optional.ofNullable(p.getTotalReviews()).orElse(0))
                .max(Integer::compare)
                .orElse(1);

        /* ================= CONVERT TO DTO ================= */

        List<CompareProductDTO> comparedProducts = products.stream()
                .map(p -> convertToDTO(p, maxPrice, maxRating, maxReviews))
                .collect(Collectors.toList());

        /* ================= FIND BEST PRODUCT ================= */

        CompareProductDTO bestProduct = comparedProducts.stream()
                .max(Comparator.comparing(CompareProductDTO::getScore))
                .orElse(null);

        String reason = generateReason(bestProduct);

        return new CompareResponse(comparedProducts, bestProduct, reason);
    }

    /* ================= SMART SCORE CALCULATION ================= */

    private CompareProductDTO convertToDTO(Product product,
                                           double maxPrice,
                                           double maxRating,
                                           int maxReviews) {

        double rating = Optional.ofNullable(product.getAverageRating()).orElse(0.0);
        int reviewCount = Optional.ofNullable(product.getTotalReviews()).orElse(0);
        double price = Optional.ofNullable(product.getPrice()).orElse(1.0);
        int stock = Optional.ofNullable(product.getStock()).orElse(0);

        /* ================= NORMALIZED SCORES ================= */

        double ratingScore = maxRating == 0 ? 0 : rating / maxRating;
        double reviewScore = maxReviews == 0 ? 0 : (double) reviewCount / maxReviews;
        double priceScore = maxPrice == 0 ? 0 : 1 - (price / maxPrice);
        double stockScore = stock > 0 ? 1 : 0;

        /* ================= WEIGHTS ================= */

        double ratingWeight = 0.4;
        double priceWeight = 0.3;
        double reviewWeight = 0.2;
        double stockWeight = 0.1;

        double finalScore =
                (ratingScore * ratingWeight) +
                (priceScore * priceWeight) +
                (reviewScore * reviewWeight) +
                (stockScore * stockWeight);

        // Convert to 0-100 scale
        finalScore = Math.round(finalScore * 100);

        /* ================= BUILD DTO ================= */

        CompareProductDTO dto = new CompareProductDTO();
        dto.setId(product.getId());
        dto.setTitle(product.getTitle());
        dto.setBrand(product.getBrand());
        dto.setPrice(price);
        dto.setRating(rating);
        dto.setReviewCount(reviewCount);
        dto.setStock(stock);
        dto.setImages(product.getImages());  // ✅ Image fix
        dto.setScore(finalScore);

        return dto;
    }

    /* ================= RECOMMENDATION MESSAGE ================= */

    private String generateReason(CompareProductDTO best) {

        if (best == null) {
            return "No recommendation available.";
        }

        return "Recommended due to strong overall performance with rating "
                + best.getRating()
                + ", "
                + best.getReviewCount()
                + " reviews and competitive pricing.";
    }
    @Override
    public Product reduceStock(String id, Integer quantity) {

        Product product = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Product not found"));

        int updatedStock =
                Math.max(product.getStock() - quantity, 0);

        product.setStock(updatedStock);

        return repository.save(product);
    }
}