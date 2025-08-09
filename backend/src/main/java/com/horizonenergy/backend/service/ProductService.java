package com.horizonenergy.backend.service;

import com.horizonenergy.backend.model.Product;
import com.horizonenergy.backend.model.ProductRepository;
import com.horizonenergy.backend.model.ProductType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {
    
    @Autowired
    private ProductRepository productRepository;

    public List<Product> getAllActiveProducts() {
        return productRepository.findByActiveTrue();
    }

    public List<Product> getProductsByType(ProductType productType) {
        return productRepository.findByProductType(productType);
    }

    public List<Product> getProductsByTag(String tag) {
        return productRepository.findByTag(tag);
    }

    public List<Product> getAvailableForPurchase() {
        return productRepository.findByAvailableForPurchaseTrue();
    }

    public List<Product> getAvailableForReservation() {
        return productRepository.findByAvailableForReservationTrue();
    }

    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    public boolean isProductAvailableForPurchase(Long productId) {
        Optional<Product> product = productRepository.findById(productId);
        return product.isPresent() && 
               product.get().isActive() && 
               product.get().isAvailableForPurchase() &&
               product.get().getStockQuantity() > 0;
    }

    public boolean isProductAvailableForReservation(Long productId) {
        Optional<Product> product = productRepository.findById(productId);
        return product.isPresent() && 
               product.get().isActive() && 
               product.get().isAvailableForReservation();
    }
} 