package com.zahid.retailpos.serviceImpl;

import com.zahid.retailpos.entity.Product;
import com.zahid.retailpos.entity.Shop;
import com.zahid.retailpos.exception.DuplicateResourceException;
import com.zahid.retailpos.exception.ResourceNotFoundException;
import com.zahid.retailpos.repository.ProductRepository;
import com.zahid.retailpos.repository.ShopRepository;
import com.zahid.retailpos.security.TenantContext;
import com.zahid.retailpos.service.ProductService;
import com.zahid.retailpos.specification.ProductSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ShopRepository shopRepository;

    public ProductServiceImpl(ProductRepository productRepository, ShopRepository shopRepository) {
        this.productRepository = productRepository;
        this.shopRepository = shopRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Product> searchProducts(String keyword, String category, Boolean lowStockOnly, Pageable pageable) {
        Long shopId = TenantContext.getCurrentShopId();
        return productRepository.findAll(
                ProductSpecification.filterProducts(shopId, keyword, category, lowStockOnly),
                pageable
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Product getProductById(Long id) {
        Long shopId = TenantContext.getCurrentShopId();
        return productRepository.findById(id)
                .filter(Product::isActive)
                .filter(p -> shopId == null || (p.getShop() != null && p.getShop().getId().equals(shopId)))
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    @Override
    @Transactional
    public Product createProduct(Product product) {
        Long shopId = TenantContext.getCurrentShopId();
        Shop shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new ResourceNotFoundException("Active shop not found for current user"));

        if (productRepository.existsByShopIdAndSku(shopId, product.getSku())) {
            throw new DuplicateResourceException("Product with SKU '" + product.getSku() + "' already exists in your shop");
        }

        product.setShop(shop);
        return productRepository.save(product);
    }

    @Override
    @Transactional
    public Product updateProduct(Long id, Product updated) {
        Product existing = getProductById(id);
        Long shopId = existing.getShop().getId();

        if (!existing.getSku().equalsIgnoreCase(updated.getSku())
                && productRepository.existsByShopIdAndSku(shopId, updated.getSku())) {
            throw new DuplicateResourceException("Another product in your shop already uses SKU '" + updated.getSku() + "'");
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
    
    @Override
    @Transactional
    public Product updateProductImage(Long id, String imageUrl) {
        Product existing = getProductById(id);
        existing.setImageUrl(imageUrl);
        return productRepository.save(existing);
    }
}