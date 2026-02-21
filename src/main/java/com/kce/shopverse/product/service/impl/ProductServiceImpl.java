package com.kce.shopverse.product.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

        // 🔥 Ensure sellerEmail stored in lowercase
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

        return repository.findBySellerEmail(
                sellerEmail.trim().toLowerCase()
        );
    }
}
