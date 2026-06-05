package com.kce.shopverse.product.repository;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
import com.kce.shopverse.product.model.Product;

public interface ProductRepository extends MongoRepository<Product, String> {

    List<Product> findByCategoryId(String categoryId);

    List<Product> findBySellerEmailIgnoreCase(String sellerEmail);

    List<Product> findByStatusIgnoreCase(String status);   // ✅ FIXED

    List<Product> findByCategoryIdAndStatus(String categoryId, String status);
    
    
}