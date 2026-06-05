package com.kce.shopverse.product.service;

import java.util.List;

import com.kce.shopverse.product.dto.CompareRequest;
import com.kce.shopverse.product.dto.CompareResponse;
import com.kce.shopverse.product.model.Product;

public interface ProductService {

    Product saveProduct(Product product);

    List<Product> getAllProducts();

    Product getProductById(String id);

    void deleteProduct(String id);

    List<Product> getProductsByCategory(String categoryId);

    List<Product> getProductsBySeller(String sellerEmail);

    List<Product> getProductsByStatus(String status);

    List<Product> getApprovedProductsByCategory(String categoryId);

    CompareResponse compareProducts(CompareRequest request);

    /* ================= NEW ================= */

    Product reduceStock(String id, Integer quantity);
}