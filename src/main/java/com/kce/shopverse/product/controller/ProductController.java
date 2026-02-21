package com.kce.shopverse.product.controller;

import java.util.List;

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

        // 🔥 ALWAYS SAVE EMAIL IN LOWERCASE
        if (product.getSellerEmail() != null) {
            product.setSellerEmail(product.getSellerEmail().trim().toLowerCase());
        }

        return service.saveProduct(product);
    }

    /* ================= GET ALL PRODUCTS ================= */
    @GetMapping
    public List<Product> getAllProducts() {
        return service.getAllProducts();
    }

    /* ================= GET PRODUCT BY ID ================= */
    @GetMapping("/{id}")
    public Product getProduct(@PathVariable String id) {
        return service.getProductById(id);
    }

    /* ================= GET BY CATEGORY ================= */
    @GetMapping("/category/{categoryId}")
    public List<Product> getProductsByCategory(@PathVariable String categoryId) {
        return service.getProductsByCategory(categoryId);
    }

    /* ================= GET BY SELLER EMAIL ================= */
    @GetMapping("/seller/{email}")
    public List<Product> getProductsBySeller(@PathVariable String email) {

        // 🔥 NORMALIZE EMAIL
        return service.getProductsBySeller(email.trim().toLowerCase());
    }

    /* ================= UPDATE PRODUCT ================= */
    @PutMapping("/{id}")
    public Product updateProduct(@PathVariable String id,
                                 @Valid @RequestBody Product product) {

        Product existing = service.getProductById(id);

        existing.setTitle(product.getTitle());
        existing.setBrand(product.getBrand());
        existing.setCategoryId(product.getCategoryId());
        existing.setPrice(product.getPrice());
        existing.setMrp(product.getMrp());
        existing.setDiscount(product.getDiscount());
        existing.setStock(product.getStock());
        existing.setImages(product.getImages());
        existing.setDescription(product.getDescription());

        return service.saveProduct(existing);
    }

    /* ================= DELETE PRODUCT ================= */
    @DeleteMapping("/{id}")
    public String deleteProduct(@PathVariable String id) {
        service.deleteProduct(id);
        return "Product Deleted Successfully";
    }

    /* ================= REDUCE STOCK ================= */
    @PostMapping("/reduce-stock")
    public String reduceStock(@RequestParam String productId,
                              @RequestParam int quantity) {

        Product product = service.getProductById(productId);

        if (product.getStock() < quantity) {
            throw new RuntimeException("Not enough stock available");
        }

        product.setStock(product.getStock() - quantity);
        service.saveProduct(product);

        return "Stock reduced successfully";
    }
}
