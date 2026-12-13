package com.zahid.retailpos.service;

import com.zahid.retailpos.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductService {
    Page<Product> searchProducts(String keyword, String category, Boolean lowStockOnly, Pageable pageable);
    Product getProductById(Long id);
    Product createProduct(Product product);
    Product updateProduct(Long id, Product updatedProduct);
    void deleteProduct(Long id);
    
    Product updateProductImage(Long id, String imageUrl);
}