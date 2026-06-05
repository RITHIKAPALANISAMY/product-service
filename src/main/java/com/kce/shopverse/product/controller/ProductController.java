package com.kce.shopverse.product.controller;

import java.util.List;
import com.kce.shopverse.product.dto.CompareRequest;
import com.kce.shopverse.product.dto.CompareResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.kce.shopverse.product.model.Product;
import com.kce.shopverse.product.service.ProductService;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {

    @Autowired
    private ProductService service;

    /* ================= CREATE PRODUCT ================= */
    @PostMapping
    public Product createProduct(@Valid @RequestBody Product product) {

        if (product.getSellerEmail() != null) {
            product.setSellerEmail(product.getSellerEmail().trim().toLowerCase());
        }

        product.setStatus("PENDING");
        return service.saveProduct(product);
    }

    /* ================= GET APPROVED PRODUCTS (BUYER) ================= */
    @GetMapping("/approved")
    public List<Product> getApprovedProducts() {
        return service.getProductsByStatus("APPROVED");
    }

    /* ================= ADMIN: GET ALL PRODUCTS ================= */
    @GetMapping("/admin/all")
    public List<Product> getAllProductsForAdmin() {
        return service.getAllProducts();
    }

    /* ================= GET BY CATEGORY ================= */
    @GetMapping("/category/{categoryId}")
    public List<Product> getProductsByCategory(@PathVariable String categoryId) {
        return service.getApprovedProductsByCategory(categoryId);
    }

    /* ================= GET PRODUCT BY ID ================= */
    @GetMapping("/view/{id}")
    public Product getProduct(@PathVariable String id) {
        return service.getProductById(id);
    }

    /* ================= ADMIN: APPROVE ================= */
    @PutMapping("/admin/{id}/approve")
    public Product approveProduct(@PathVariable String id) {
        Product product = service.getProductById(id);
        product.setStatus("APPROVED");
        return service.saveProduct(product);
    }

    /* ================= ADMIN: REJECT ================= */
    @PutMapping("/admin/{id}/reject")
    public Product rejectProduct(@PathVariable String id) {
        Product product = service.getProductById(id);
        product.setStatus("REJECTED");
        return service.saveProduct(product);
    }

    /* ================= DELETE ================= */
    @DeleteMapping("/{id}")
    public String deleteProduct(@PathVariable String id) {
        service.deleteProduct(id);
        return "Product Deleted Successfully";
    }
    /* ================= GET PRODUCTS BY SELLER ================= */
    @GetMapping("/seller/{email}")
    public List<Product> getProductsBySeller(@PathVariable String email) {
        return service.getProductsBySeller(email.trim().toLowerCase());
    }
    /* ================= UPDATE PRODUCT ================= */
    @PutMapping("/{id}")
    public Product updateProduct(@PathVariable String id,
                                 @RequestBody Product product) {

        Product existing = service.getProductById(id);

        existing.setTitle(product.getTitle());
        existing.setBrand(product.getBrand());
        existing.setCategoryId(product.getCategoryId());
        existing.setMrp(product.getMrp());
        existing.setDiscount(product.getDiscount());
        existing.setPrice(product.getPrice());
        existing.setStock(product.getStock());
        existing.setImages(product.getImages());
        existing.setDescription(product.getDescription());

        return service.saveProduct(existing);
    }
    /* ================= COMPARE PRODUCTS ================= */
    @PostMapping("/compare")
    public CompareResponse compareProducts(@RequestBody CompareRequest request) {
        return service.compareProducts(request);
    }
    @GetMapping("/reduce-stock/{id}")
    public Product reduceStock(
            @PathVariable String id,
            @RequestParam Integer quantity) {

        return service.reduceStock(id, quantity);
    }
}