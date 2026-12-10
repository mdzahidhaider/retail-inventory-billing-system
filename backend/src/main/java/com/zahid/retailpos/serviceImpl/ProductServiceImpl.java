package com.zahid.retailpos.serviceImpl;

import com.zahid.retailpos.entity.Product;
import com.zahid.retailpos.exception.DuplicateResourceException;
import com.zahid.retailpos.exception.ResourceNotFoundException;
import com.zahid.retailpos.repository.ProductRepository;
import com.zahid.retailpos.service.ProductService;
import com.zahid.retailpos.specification.ProductSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Product> searchProducts(String keyword, String category, Boolean lowStockOnly, Pageable pageable) {
        return productRepository.findAll(
                ProductSpecification.filterProducts(keyword, category, lowStockOnly),
                pageable
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .filter(Product::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    @Override
    @Transactional
    public Product createProduct(Product product) {
        if (productRepository.existsBySku(product.getSku())) {
            throw new DuplicateResourceException("Product with SKU '" + product.getSku() + "' already exists");
        }
        return productRepository.save(product);
    }

    @Override
    @Transactional
    public Product updateProduct(Long id, Product updated) {
        Product existing = getProductById(id);

        if (!existing.getSku().equalsIgnoreCase(updated.getSku())
                && productRepository.existsBySku(updated.getSku())) {
            throw new DuplicateResourceException("Another product already uses SKU '" + updated.getSku() + "'");
        }

        existing.setSku(updated.getSku());
        existing.setName(updated.getName());
        existing.setCategory(updated.getCategory());
        existing.setCostPrice(updated.getCostPrice());
        existing.setSellingPrice(updated.getSellingPrice());
        existing.setGstPercent(updated.getGstPercent());
        existing.setStockQuantity(updated.getStockQuantity());
        existing.setReorderLevel(updated.getReorderLevel());

        return productRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        Product existing = getProductById(id);
        existing.setActive(false); // Soft delete preserves historical invoice data
        productRepository.save(existing);
    }
}