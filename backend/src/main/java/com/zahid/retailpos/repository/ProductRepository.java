package com.zahid.retailpos.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.zahid.retailpos.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    Optional<Product> findBySku(String sku);

    boolean existsBySku(String sku);

    List<Product> findByActiveTrueOrderByNameAsc();
    
    boolean existsByShopIdAndSku(Long shopId, String sku);
    
    @Query("SELECT p FROM Product p WHERE p.shop.id = :shopId AND p.active = true AND p.stockQuantity <= p.reorderLevel ORDER BY p.stockQuantity ASC")
    List<Product> findLowStockProducts(@Param("shopId") Long shopId);

    long countByShopIdAndActiveTrue(Long shopId);
}